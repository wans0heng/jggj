#!/usr/bin/env python3
"""Probe and download only known original-client update endpoints; never modifies remote services."""
import concurrent.futures
import hashlib
import json
import os
import pathlib
import time
import urllib.error
import urllib.parse
import urllib.request

OUT = pathlib.Path(os.environ.get("OUT_DIR", "output/original-update-probe"))
OUT.mkdir(parents=True, exist_ok=True)
SERVICE_ID = os.environ.get("SERVICE_ID", "4001")
VERSION = os.environ.get("CLIENT_VERSION", "0.1.251")
API = os.environ.get("VERSION_API", "https://lb.zxgl.net/game/getVersion")
KNOWN_ROOTS = [
    "https://4007151206.cdn.123clouddisk.com/4007151206/ZZ",
    "https://4007151206.cdn.123clouddisk.cn/4007151206/ZZ",
]
KNOWN_PATHS = [
    "update.txt", "filelist.txt", "insidelist.txt",
    "version.json", "recommend.json",
]

def fetch(url, timeout=25):
    req = urllib.request.Request(url, headers={
        "User-Agent": "OriginalClientResourceProbe/1.0",
        "Accept": "*/*",
        "Cache-Control": "no-cache",
    })
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            body = r.read()
            return {"url": url, "final_url": r.geturl(), "status": r.status,
                    "headers": dict(r.headers.items()), "body": body, "error": None}
    except urllib.error.HTTPError as e:
        body = e.read()
        return {"url": url, "final_url": e.geturl(), "status": e.code,
                "headers": dict(e.headers.items()), "body": body, "error": str(e)}
    except Exception as e:
        return {"url": url, "final_url": None, "status": None,
                "headers": {}, "body": b"", "error": repr(e)}

def save_result(label, result):
    safe = "".join(c if c.isalnum() or c in "-_." else "_" for c in label)
    body = result["body"]
    if body:
        (OUT / (safe + ".body")).write_bytes(body)
    summary = {k: v for k, v in result.items() if k != "body"}
    summary["body_bytes"] = len(body)
    summary["sha256"] = hashlib.sha256(body).hexdigest() if body else None
    summary["body_preview"] = body[:300].decode("utf-8", "replace")
    return summary

def main():
    query = urllib.parse.urlencode({"serviceId": SERVICE_ID, "version": VERSION})
    version_result = fetch(API + "?" + query)
    report = {"version_api": save_result("version-api", version_result),
              "known_roots": KNOWN_ROOTS, "probes": []}
    roots = list(KNOWN_ROOTS)
    if version_result["status"] == 200:
        try:
            payload = json.loads(version_result["body"].decode("utf-8-sig"))
            report["version_json"] = payload
            update_url = payload.get("updateUrl")
            if isinstance(update_url, str) and update_url.startswith("https://"):
                roots.insert(0, update_url.rstrip("/"))
        except Exception as e:
            report["version_json_error"] = repr(e)
    # Preserve order while removing duplicates. Probe only filenames already found in APK/docs.
    roots = list(dict.fromkeys(roots))
    tasks = [(root, path) for root in roots for path in KNOWN_PATHS]
    with concurrent.futures.ThreadPoolExecutor(max_workers=5) as pool:
        futures = {pool.submit(fetch, root + "/" + path): (root, path) for root, path in tasks}
        for future in concurrent.futures.as_completed(futures):
            root, path = futures[future]
            result = future.result()
            label = urllib.parse.urlparse(root).netloc + "_" + path
            summary = save_result(label, result)
            summary["root"] = root
            summary["path"] = path
            report["probes"].append(summary)
    report["probes"].sort(key=lambda x: (x["root"], x["path"]))
    (OUT / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2))
    lines = [
        "Original-client update resource probe",
        "version API: HTTP %s (%s bytes)" % (report["version_api"]["status"], report["version_api"]["body_bytes"]),
        "version JSON: %s" % json.dumps(report.get("version_json", {}), ensure_ascii=False),
        "",
        "HTTP results (200 means downloaded; 403/404 are endpoint evidence, not proof the host is invalid):",
    ]
    for p in report["probes"]:
        lines.append("%-4s %7s bytes  %s" % (p["status"], p["body_bytes"], p["url"]))
    (OUT / "summary.txt").write_text("\n".join(lines) + "\n")
    print("\n".join(lines))

if __name__ == "__main__":
    main()
