package net.zxgl.testserver

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.ByteArrayInputStream

/**
 * Compatibility endpoints for the original game's resource updater.
 *
 * The three opaque client manifests (recommend/inside/bundle map) are served
 * verbatim when supplied by the operator; they are never fabricated.
 */
object OriginalUpdateProtocol {
    private val controlFiles = setOf(
        "version.json", "recommend.json", "update.txt",
        "filelist.txt", "insidelist.txt", "bundlemap.map.txt"
    )

    private fun normalizedPath(path: String): String {
        // Accept both the legacy /test/ resource prefix and the client-facing /game/ alias.
        if (path.startsWith("/test/")) return path.removePrefix("/test")
        if (path.startsWith("/game/") && path != "/game/getVersion") return path.removePrefix("/game")
        return path
    }

    fun handles(path: String): Boolean = normalizedPath(path) in setOf(
        "/version.json", "/recommend.json", "/update.txt",
        "/filelist.txt", "/insidelist.txt", "/bundlemap.map.txt",
        "/game/getVersion"
    )

    fun serve(context: Context, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val path = normalizedPath(session.uri)
        if (session.method != NanoHTTPD.Method.GET && session.method != NanoHTTPD.Method.HEAD) {
            return text(NanoHTTPD.Response.Status.METHOD_NOT_ALLOWED, "method not allowed")
        }
        val root = ResourceCatalog.root(context)
            ?: return text(NanoHTTPD.Response.Status.SERVICE_UNAVAILABLE, "resource directory not configured")

        if (path == "/game/getVersion") {
            val host = session.headers["host"].orEmpty().ifBlank { "127.0.0.1:8787" }
            val scheme = session.headers["x-forwarded-proto"]?.substringBefore(',')?.trim()
                ?.takeIf { it == "http" || it == "https" } ?: "http"
            val base = "$scheme://$host"
            val body = JSONObject()
                .put("ret", 0)
                .put("ts", false)
                .put("updateUrl", base)
                .put("version", ResourceCatalog.version(context))
            return NanoHTTPD.newFixedLengthResponse(
                NanoHTTPD.Response.Status.OK, "application/json; charset=utf-8", body.toString()
            )
        }

        if (path == "/update.txt") {
            val manifest = runCatching { ResourceCatalog.updateManifestText(context) }.getOrElse {
                return text(NanoHTTPD.Response.Status.SERVICE_UNAVAILABLE, it.message ?: "manifest unavailable")
            }
            val body = manifest
            return NanoHTTPD.newFixedLengthResponse(
                NanoHTTPD.Response.Status.OK, "text/plain; charset=utf-8", body
            )
        }

        val name = path.removePrefix("/")
        if (name in controlFiles) {
            val sourceRoot = when (name) {
                "filelist.txt" -> root
                "update.txt" -> return text(NanoHTTPD.Response.Status.NOT_FOUND, "not found")
                else -> ResourceCatalog.controlRootPath(context)
                    ?: return text(NanoHTTPD.Response.Status.SERVICE_UNAVAILABLE, "control directory not configured")
            }
            if (name == "version.json") {
                val host = session.headers["host"].orEmpty().ifBlank { "127.0.0.1:8787" }
                val scheme = session.headers["x-forwarded-proto"]?.substringBefore(',')?.trim()
                    ?.takeIf { it == "http" || it == "https" } ?: "http"
                val body = JSONObject().put("ret", 0).put("ts", false)
                    .put("updateUrl", "$" + "scheme://$" + "host").put("version", ResourceCatalog.version(context))
                return NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "application/json; charset=utf-8", body.toString())
            }
            val file = File(sourceRoot, name)
            if (!file.isFile || !file.canRead()) {
                return text(NanoHTTPD.Response.Status.NOT_FOUND, "$name not uploaded")
            }
            return fileResponse(file, session)
        }
        return text(NanoHTTPD.Response.Status.NOT_FOUND, "not found")
    }

    fun serveResourceFile(file: File, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response =
        fileResponse(file, session)

    private fun fileResponse(file: File, session: NanoHTTPD.IHTTPSession): NanoHTTPD.Response {
        val length = file.length()
        val rangeHeader = session.headers["range"]
        val response: NanoHTTPD.Response
        if (rangeHeader.isNullOrBlank()) {
            response = NanoHTTPD.newFixedLengthResponse(
                NanoHTTPD.Response.Status.OK,
                "application/octet-stream",
                if (session.method == NanoHTTPD.Method.HEAD) ByteArrayInputStream(ByteArray(0)) else file.inputStream().buffered(),
                if (session.method == NanoHTTPD.Method.HEAD) 0L else length
            )
            response.addHeader("Content-Length", length.toString())
        } else {
            val match = Regex("^bytes=(\\d*)-(\\d*)$").matchEntire(rangeHeader.trim())
                ?: return rangeNotSatisfiable(length)
            val first = match.groupValues[1]
            val last = match.groupValues[2]
            val start: Long
            val end: Long
            if (first.isEmpty()) {
                val suffix = last.toLongOrNull()?.takeIf { it > 0L } ?: return rangeNotSatisfiable(length)
                start = (length - suffix).coerceAtLeast(0L)
                end = length - 1L
            } else {
                start = first.toLongOrNull() ?: return rangeNotSatisfiable(length)
                end = if (last.isEmpty()) length - 1L else last.toLongOrNull() ?: return rangeNotSatisfiable(length)
            }
            if (length == 0L || start < 0L || start >= length || end < start) return rangeNotSatisfiable(length)
            val boundedEnd = end.coerceAtMost(length - 1L)
            val count = boundedEnd - start + 1L
            val input = file.inputStream().buffered()
            var skipped = 0L
            while (skipped < start) {
                val step = input.skip(start - skipped)
                if (step <= 0L) {
                    input.close()
                    return rangeNotSatisfiable(length)
                }
                skipped += step
            }
            response = NanoHTTPD.newFixedLengthResponse(
                NanoHTTPD.Response.Status.PARTIAL_CONTENT,
                "application/octet-stream",
                if (session.method == NanoHTTPD.Method.HEAD) ByteArrayInputStream(ByteArray(0)) else input,
                if (session.method == NanoHTTPD.Method.HEAD) 0L else count
            )
            response.addHeader("Content-Range", "bytes $start-$boundedEnd/$length")
            response.addHeader("Content-Length", count.toString())
        }
        response.addHeader("Accept-Ranges", "bytes")
        response.addHeader("Cache-Control", "public, max-age=60")
        return response
    }

    private fun rangeNotSatisfiable(length: Long): NanoHTTPD.Response =
        NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.RANGE_NOT_SATISFIABLE, "text/plain", "")
            .also {
                it.addHeader("Content-Range", "bytes */$length")
                it.addHeader("Accept-Ranges", "bytes")
            }

    private fun text(status: NanoHTTPD.Response.IStatus, value: String): NanoHTTPD.Response =
        NanoHTTPD.newFixedLengthResponse(status, "text/plain; charset=utf-8", value)
}
