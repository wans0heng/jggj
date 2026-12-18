# Static inspection of all Unity runtime bundles

- Scope: every assets/*.bundle entry in the original APK, capped at 250 largest entries.
- Method: UnityPy serialized-object metadata and raw TextAsset bytes only; no embedded code is executed.
- Bundle entries found: 2247

## assets/scene_01_hyc_final.bundle
- bytes=69688853 sha256=d584d95b0ca9f28bd68b14582ccc42c8cff37a545fc8e46c03f406285716bf45 objects=20125 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 282, 'Texture2D': 104, 'Mesh': 977, 'Shader': 7, 'AnimationClip': 14, 'AnimatorController': 8, 'MonoScript': 17, 'Flare': 1, 'NavMeshData': 1, 'LightProbes': 1, 'LightingSettings': 1, 'MonoBehaviour': 341, 'GameObject': 5339, 'Transform': 5339, 'Camera': 2, 'MeshRenderer': 2621, 'MeshFilter': 2622, 'Skybox': 1, 'MeshCollider': 900, 'BoxCollider': 3, 'Animator': 45, 'RenderSettings': 1, 'Light': 2, 'LensFlare': 1, 'SkinnedMeshRenderer': 53, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'ParticleSystem': 177, 'ParticleSystemRenderer': 177, 'LODGroup': 1083, 'LightProbeGroup': 1}
- MonoScript[1394] name=''
- MonoScript[1395] name=''
- MonoScript[1396] name=''
- MonoScript[1397] name=''
- MonoScript[1398] name=''
- MonoScript[1399] name=''
- MonoScript[1400] name=''
- MonoScript[1401] name=''
- MonoScript[1402] name=''
- MonoScript[1403] name=''
- MonoScript[1404] name=''
- MonoScript[1405] name=''
- MonoScript[1406] name=''
- MonoScript[1407] name=''
- MonoScript[1408] name=''
- MonoScript[1409] name=''
- MonoScript[1410] name=''
- MonoBehaviour[1415] name=''
- MonoBehaviour[1416] name=''
- MonoBehaviour[19786] name=''
- MonoBehaviour[19787] name=''
- MonoBehaviour[19788] name=''
- MonoBehaviour[19789] name=''
- MonoBehaviour[19790] name=''
- MonoBehaviour[19791] name=''
- MonoBehaviour[19792] name=''
- MonoBehaviour[19793] name=''
- MonoBehaviour[19794] name=''
- MonoBehaviour[19795] name=''
- MonoBehaviour[19796] name=''
- MonoBehaviour[19797] name=''
- MonoBehaviour[19798] name=''
- MonoBehaviour[19799] name=''
- MonoBehaviour[19800] name=''
- MonoBehaviour[19801] name=''
- MonoBehaviour[19802] name=''
- MonoBehaviour[19803] name=''
- MonoBehaviour[19804] name=''
- MonoBehaviour[19805] name=''
- MonoBehaviour[19806] name=''
- MonoBehaviour[19807] name=''
- MonoBehaviour[19808] name=''
- MonoBehaviour[19809] name=''
- MonoBehaviour[19810] name=''
- MonoBehaviour[19811] name=''
- MonoBehaviour[19812] name=''
- MonoBehaviour[19813] name=''
- MonoBehaviour[19814] name=''
- MonoBehaviour[19815] name=''
- MonoBehaviour[19816] name=''
- MonoBehaviour[19817] name=''
- MonoBehaviour[19818] name=''
- MonoBehaviour[19819] name=''
- MonoBehaviour[19820] name=''
- MonoBehaviour[19821] name=''
- MonoBehaviour[19822] name=''
- MonoBehaviour[19823] name=''
- MonoBehaviour[19824] name=''
- MonoBehaviour[19825] name=''
- MonoBehaviour[19826] name=''
- MonoBehaviour[19827] name=''
- MonoBehaviour[19828] name=''
- MonoBehaviour[19829] name=''
- MonoBehaviour[19830] name=''
- MonoBehaviour[19831] name=''
- MonoBehaviour[19832] name=''
- MonoBehaviour[19833] name=''
- MonoBehaviour[19834] name=''
- MonoBehaviour[19835] name=''
- MonoBehaviour[19836] name=''
- MonoBehaviour[19837] name=''
- MonoBehaviour[19838] name=''
- MonoBehaviour[19839] name=''
- MonoBehaviour[19840] name=''
- MonoBehaviour[19841] name=''
- MonoBehaviour[19842] name=''
- MonoBehaviour[19843] name=''
- MonoBehaviour[19844] name=''
- MonoBehaviour[19845] name=''
- MonoBehaviour[19846] name=''
## assets/z8.bundle
- bytes=48291268 sha256=83b01b73c989d2a757c060652ff6aca09a959b491fd6895046510720412587db objects=13749 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 1557, 'Texture2D': 378, 'Mesh': 1724, 'Shader': 5, 'Texture2DArray': 17, 'MonoScript': 4, 'GameObject': 2392, 'Transform': 2392, 'Camera': 1, 'MeshRenderer': 1777, 'MeshFilter': 1777, 'MeshCollider': 1712, 'RenderSettings': 1, 'Light': 1, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'MonoBehaviour': 6, 'Skybox': 1}
- MonoScript[3674] name=''
- MonoScript[3675] name=''
- MonoScript[3676] name=''
- MonoScript[3677] name=''
- MonoBehaviour[13740] name=''
- MonoBehaviour[13741] name=''
- MonoBehaviour[13742] name=''
- MonoBehaviour[13743] name=''
- MonoBehaviour[13745] name=''
- MonoBehaviour[13746] name=''
## assets/z7.bundle
- bytes=46866244 sha256=c8d118ffe017050843fb3f38bcaa8973de6d80bce92ba08a5220499733c6a952 objects=10345 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 1135, 'Texture2D': 346, 'Mesh': 1330, 'Shader': 5, 'Texture2DArray': 17, 'MonoScript': 4, 'Cubemap': 1, 'GameObject': 1746, 'Transform': 1746, 'Camera': 1, 'MeshRenderer': 1341, 'MeshFilter': 1341, 'MeshCollider': 1320, 'RenderSettings': 1, 'Light': 1, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'MonoBehaviour': 5, 'Skybox': 1}
- MonoScript[2827] name=''
- MonoScript[2828] name=''
- MonoScript[2829] name=''
- MonoScript[2830] name=''
- MonoBehaviour[10337] name=''
- MonoBehaviour[10338] name=''
- MonoBehaviour[10339] name=''
- MonoBehaviour[10341] name=''
- MonoBehaviour[10342] name=''
## assets/scene_03_tys_final.bundle
- bytes=46067738 sha256=b1c4a808a761d2b93ea3b63e28645706ef60b86c1cc869cbcc2e5ee202f6fa09 objects=12662 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 205, 'Texture2D': 86, 'Mesh': 719, 'Shader': 7, 'MonoScript': 16, 'Flare': 1, 'LightProbes': 1, 'LightingSettings': 1, 'MonoBehaviour': 327, 'GameObject': 2989, 'Transform': 2989, 'Camera': 2, 'MeshRenderer': 1822, 'MeshFilter': 1823, 'Skybox': 1, 'MeshCollider': 650, 'Animator': 1, 'RenderSettings': 1, 'Light': 1, 'LensFlare': 1, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'ParticleSystem': 121, 'ParticleSystemRenderer': 121, 'LODGroup': 772, 'LightProbeGroup': 1}
- MonoScript[1019] name=''
- MonoScript[1020] name=''
- MonoScript[1021] name=''
- MonoScript[1022] name=''
- MonoScript[1023] name=''
- MonoScript[1024] name=''
- MonoScript[1025] name=''
- MonoScript[1026] name=''
- MonoScript[1027] name=''
- MonoScript[1028] name=''
- MonoScript[1029] name=''
- MonoScript[1030] name=''
- MonoScript[1031] name=''
- MonoScript[1032] name=''
- MonoScript[1033] name=''
- MonoScript[1034] name=''
- MonoBehaviour[1038] name=''
- MonoBehaviour[1039] name=''
- MonoBehaviour[12337] name=''
- MonoBehaviour[12338] name=''
- MonoBehaviour[12339] name=''
- MonoBehaviour[12340] name=''
- MonoBehaviour[12341] name=''
- MonoBehaviour[12342] name=''
- MonoBehaviour[12343] name=''
- MonoBehaviour[12344] name=''
- MonoBehaviour[12345] name=''
- MonoBehaviour[12346] name=''
- MonoBehaviour[12347] name=''
- MonoBehaviour[12348] name=''
- MonoBehaviour[12349] name=''
- MonoBehaviour[12350] name=''
- MonoBehaviour[12351] name=''
- MonoBehaviour[12352] name=''
- MonoBehaviour[12353] name=''
- MonoBehaviour[12354] name=''
- MonoBehaviour[12355] name=''
- MonoBehaviour[12356] name=''
- MonoBehaviour[12357] name=''
- MonoBehaviour[12358] name=''
- MonoBehaviour[12359] name=''
- MonoBehaviour[12360] name=''
- MonoBehaviour[12361] name=''
- MonoBehaviour[12362] name=''
- MonoBehaviour[12363] name=''
- MonoBehaviour[12364] name=''
- MonoBehaviour[12365] name=''
- MonoBehaviour[12366] name=''
- MonoBehaviour[12367] name=''
- MonoBehaviour[12368] name=''
- MonoBehaviour[12369] name=''
- MonoBehaviour[12370] name=''
- MonoBehaviour[12371] name=''
- MonoBehaviour[12372] name=''
- MonoBehaviour[12373] name=''
- MonoBehaviour[12374] name=''
- MonoBehaviour[12375] name=''
- MonoBehaviour[12376] name=''
- MonoBehaviour[12377] name=''
- MonoBehaviour[12378] name=''
- MonoBehaviour[12379] name=''
- MonoBehaviour[12380] name=''
- MonoBehaviour[12381] name=''
- MonoBehaviour[12382] name=''
- MonoBehaviour[12383] name=''
- MonoBehaviour[12384] name=''
- MonoBehaviour[12385] name=''
- MonoBehaviour[12386] name=''
- MonoBehaviour[12387] name=''
- MonoBehaviour[12388] name=''
- MonoBehaviour[12389] name=''
- MonoBehaviour[12390] name=''
- MonoBehaviour[12391] name=''
- MonoBehaviour[12392] name=''
- MonoBehaviour[12393] name=''
- MonoBehaviour[12394] name=''
- MonoBehaviour[12395] name=''
- MonoBehaviour[12396] name=''
- MonoBehaviour[12397] name=''
- MonoBehaviour[12398] name=''
## assets/scene_06_mhsd_final.bundle
- bytes=43340751 sha256=68c3205cb9861124892e5b49011f5ef9e7ab7682ca9f4c560d8bbfa22e0a9234 objects=14214 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 156, 'Texture2D': 68, 'Mesh': 619, 'Shader': 7, 'AnimationClip': 4, 'AnimatorController': 4, 'MonoScript': 16, 'Flare': 1, 'LightProbes': 1, 'LightingSettings': 1, 'MonoBehaviour': 19, 'GameObject': 3546, 'Transform': 3546, 'Camera': 2, 'MeshRenderer': 2235, 'MeshFilter': 2232, 'Skybox': 1, 'MeshCollider': 822, 'BoxCollider': 4, 'Animator': 8, 'RenderSettings': 1, 'Light': 1, 'LensFlare': 1, 'SkinnedMeshRenderer': 7, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'LODGroup': 907, 'LightProbeGroup': 1}
- MonoScript[860] name=''
- MonoScript[861] name=''
- MonoScript[862] name=''
- MonoScript[863] name=''
- MonoScript[864] name=''
- MonoScript[865] name=''
- MonoScript[866] name=''
- MonoScript[867] name=''
- MonoScript[868] name=''
- MonoScript[869] name=''
- MonoScript[870] name=''
- MonoScript[871] name=''
- MonoScript[872] name=''
- MonoScript[873] name=''
- MonoScript[874] name=''
- MonoScript[875] name=''
- MonoBehaviour[879] name=''
- MonoBehaviour[880] name=''
- MonoBehaviour[14197] name=''
- MonoBehaviour[14198] name=''
- MonoBehaviour[14199] name=''
- MonoBehaviour[14200] name=''
- MonoBehaviour[14201] name=''
- MonoBehaviour[14202] name=''
- MonoBehaviour[14203] name=''
- MonoBehaviour[14204] name=''
- MonoBehaviour[14205] name=''
- MonoBehaviour[14206] name=''
- MonoBehaviour[14207] name=''
- MonoBehaviour[14208] name=''
- MonoBehaviour[14209] name=''
- MonoBehaviour[14210] name=''
- MonoBehaviour[14211] name=''
- MonoBehaviour[14212] name=''
- MonoBehaviour[14213] name=''
## assets/scene_05_swzz_final.bundle
- bytes=43083916 sha256=4c24c364abde86127f92aae21d64b23d9a274f013e33e5a7dde8ab8fc7cb2c36 objects=13884 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 213, 'Texture2D': 93, 'Mesh': 683, 'Shader': 7, 'AnimationClip': 2, 'AnimatorController': 2, 'MonoScript': 16, 'Flare': 1, 'LightProbes': 1, 'LightingSettings': 1, 'MonoBehaviour': 371, 'GameObject': 3300, 'Transform': 3300, 'Camera': 2, 'MeshRenderer': 2052, 'MeshFilter': 2053, 'Skybox': 1, 'MeshCollider': 787, 'Animator': 4, 'RenderSettings': 1, 'Light': 1, 'LensFlare': 1, 'SkinnedMeshRenderer': 10, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'ParticleSystem': 118, 'ParticleSystemRenderer': 118, 'LODGroup': 741, 'LightProbeGroup': 1}
- MonoScript[1002] name=''
- MonoScript[1003] name=''
- MonoScript[1004] name=''
- MonoScript[1005] name=''
- MonoScript[1006] name=''
- MonoScript[1007] name=''
- MonoScript[1008] name=''
- MonoScript[1009] name=''
- MonoScript[1010] name=''
- MonoScript[1011] name=''
- MonoScript[1012] name=''
- MonoScript[1013] name=''
- MonoScript[1014] name=''
- MonoScript[1015] name=''
- MonoScript[1016] name=''
- MonoScript[1017] name=''
- MonoBehaviour[1021] name=''
- MonoBehaviour[1022] name=''
- MonoBehaviour[13515] name=''
- MonoBehaviour[13516] name=''
- MonoBehaviour[13517] name=''
- MonoBehaviour[13518] name=''
- MonoBehaviour[13519] name=''
- MonoBehaviour[13520] name=''
- MonoBehaviour[13521] name=''
- MonoBehaviour[13522] name=''
- MonoBehaviour[13523] name=''
- MonoBehaviour[13524] name=''
- MonoBehaviour[13525] name=''
- MonoBehaviour[13526] name=''
- MonoBehaviour[13527] name=''
- MonoBehaviour[13528] name=''
- MonoBehaviour[13529] name=''
- MonoBehaviour[13530] name=''
- MonoBehaviour[13531] name=''
- MonoBehaviour[13532] name=''
- MonoBehaviour[13533] name=''
- MonoBehaviour[13534] name=''
- MonoBehaviour[13535] name=''
- MonoBehaviour[13536] name=''
- MonoBehaviour[13537] name=''
- MonoBehaviour[13538] name=''
- MonoBehaviour[13539] name=''
- MonoBehaviour[13540] name=''
- MonoBehaviour[13541] name=''
- MonoBehaviour[13542] name=''
- MonoBehaviour[13543] name=''
- MonoBehaviour[13544] name=''
- MonoBehaviour[13545] name=''
- MonoBehaviour[13546] name=''
- MonoBehaviour[13547] name=''
- MonoBehaviour[13548] name=''
- MonoBehaviour[13549] name=''
- MonoBehaviour[13550] name=''
- MonoBehaviour[13551] name=''
- MonoBehaviour[13552] name=''
- MonoBehaviour[13553] name=''
- MonoBehaviour[13554] name=''
- MonoBehaviour[13555] name=''
- MonoBehaviour[13556] name=''
- MonoBehaviour[13557] name=''
- MonoBehaviour[13558] name=''
- MonoBehaviour[13559] name=''
- MonoBehaviour[13560] name=''
- MonoBehaviour[13561] name=''
- MonoBehaviour[13562] name=''
- MonoBehaviour[13563] name=''
- MonoBehaviour[13564] name=''
- MonoBehaviour[13565] name=''
- MonoBehaviour[13566] name=''
- MonoBehaviour[13567] name=''
- MonoBehaviour[13568] name=''
- MonoBehaviour[13569] name=''
- MonoBehaviour[13570] name=''
- MonoBehaviour[13571] name=''
- MonoBehaviour[13572] name=''
- MonoBehaviour[13573] name=''
- MonoBehaviour[13574] name=''
- MonoBehaviour[13575] name=''
- MonoBehaviour[13576] name=''
## assets/scene_04_lbs_final.bundle
- bytes=42362708 sha256=ec6b765f2213b2cb86e22f506e2ca808ba1c5dd0ae4f43ec87165907cefff0aa objects=12060 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 232, 'Texture2D': 102, 'Mesh': 677, 'Shader': 7, 'MonoScript': 16, 'Flare': 1, 'LightProbes': 1, 'LightingSettings': 1, 'MonoBehaviour': 318, 'GameObject': 2825, 'Transform': 2825, 'Camera': 2, 'MeshRenderer': 1739, 'MeshFilter': 1739, 'Skybox': 1, 'MeshCollider': 688, 'BoxCollider': 1, 'Animator': 5, 'RenderSettings': 1, 'Light': 1, 'LensFlare': 1, 'SkinnedMeshRenderer': 4, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'ParticleSystem': 80, 'ParticleSystemRenderer': 80, 'LODGroup': 708, 'LightProbeGroup': 1}
- MonoScript[1020] name=''
- MonoScript[1021] name=''
- MonoScript[1022] name=''
- MonoScript[1023] name=''
- MonoScript[1024] name=''
- MonoScript[1025] name=''
- MonoScript[1026] name=''
- MonoScript[1027] name=''
- MonoScript[1028] name=''
- MonoScript[1029] name=''
- MonoScript[1030] name=''
- MonoScript[1031] name=''
- MonoScript[1032] name=''
- MonoScript[1033] name=''
- MonoScript[1034] name=''
- MonoScript[1035] name=''
- MonoBehaviour[1039] name=''
- MonoBehaviour[1040] name=''
- MonoBehaviour[11744] name=''
- MonoBehaviour[11745] name=''
- MonoBehaviour[11746] name=''
- MonoBehaviour[11747] name=''
- MonoBehaviour[11748] name=''
- MonoBehaviour[11749] name=''
- MonoBehaviour[11750] name=''
- MonoBehaviour[11751] name=''
- MonoBehaviour[11752] name=''
- MonoBehaviour[11753] name=''
- MonoBehaviour[11754] name=''
- MonoBehaviour[11755] name=''
- MonoBehaviour[11756] name=''
- MonoBehaviour[11757] name=''
- MonoBehaviour[11758] name=''
- MonoBehaviour[11759] name=''
- MonoBehaviour[11760] name=''
- MonoBehaviour[11761] name=''
- MonoBehaviour[11762] name=''
- MonoBehaviour[11763] name=''
- MonoBehaviour[11764] name=''
- MonoBehaviour[11765] name=''
- MonoBehaviour[11766] name=''
- MonoBehaviour[11767] name=''
- MonoBehaviour[11768] name=''
- MonoBehaviour[11769] name=''
- MonoBehaviour[11770] name=''
- MonoBehaviour[11771] name=''
- MonoBehaviour[11772] name=''
- MonoBehaviour[11773] name=''
- MonoBehaviour[11774] name=''
- MonoBehaviour[11775] name=''
- MonoBehaviour[11776] name=''
- MonoBehaviour[11777] name=''
- MonoBehaviour[11778] name=''
- MonoBehaviour[11779] name=''
- MonoBehaviour[11780] name=''
- MonoBehaviour[11781] name=''
- MonoBehaviour[11782] name=''
- MonoBehaviour[11783] name=''
- MonoBehaviour[11784] name=''
- MonoBehaviour[11785] name=''
- MonoBehaviour[11786] name=''
- MonoBehaviour[11787] name=''
- MonoBehaviour[11788] name=''
- MonoBehaviour[11789] name=''
- MonoBehaviour[11790] name=''
- MonoBehaviour[11791] name=''
- MonoBehaviour[11792] name=''
- MonoBehaviour[11793] name=''
- MonoBehaviour[11794] name=''
- MonoBehaviour[11795] name=''
- MonoBehaviour[11796] name=''
- MonoBehaviour[11797] name=''
- MonoBehaviour[11798] name=''
- MonoBehaviour[11799] name=''
- MonoBehaviour[11800] name=''
- MonoBehaviour[11801] name=''
- MonoBehaviour[11802] name=''
- MonoBehaviour[11803] name=''
- MonoBehaviour[11804] name=''
- MonoBehaviour[11805] name=''
## assets/high_stage_skills.bundle
- bytes=42331637 sha256=b29a99ef4d12b1a46f6ddf16d02a06447605a468ce228581f10a784248067c22 objects=104944 types={'Transform': 34108, 'Material': 2737, 'GameObject': 34108, 'MeshRenderer': 9795, 'ParticleSystemRenderer': 2925, 'Texture2D': 422, 'Mesh': 1605, 'MeshFilter': 9795, 'Animation': 3700, 'ParticleSystem': 2925, 'AnimationClip': 683, 'AudioClip': 74, 'TrailRenderer': 1654, 'Shader': 2, 'Animator': 120, 'SkinnedMeshRenderer': 42, 'AnimatorController': 44, 'AudioSource': 188, 'Light': 12, 'Avatar': 4, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/z11.bundle
- bytes=42089896 sha256=53a60f3b670b4ca9f797ba642334a5670cb93d195f94c39978d5445fcc6264f1 objects=10466 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 1138, 'Texture2D': 352, 'Mesh': 1356, 'Shader': 5, 'MonoScript': 4, 'Texture2DArray': 17, 'GameObject': 1771, 'Transform': 1771, 'Camera': 1, 'MeshRenderer': 1347, 'MeshFilter': 1347, 'MeshCollider': 1342, 'RenderSettings': 1, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'MonoBehaviour': 8, 'Skybox': 1, 'Light': 1}
- MonoScript[2834] name=''
- MonoScript[2852] name=''
- MonoScript[2853] name=''
- MonoScript[2859] name=''
- MonoBehaviour[10432] name=''
- MonoBehaviour[10434] name=''
- MonoBehaviour[10435] name=''
- MonoBehaviour[10445] name=''
- MonoBehaviour[10450] name=''
- MonoBehaviour[10455] name=''
- MonoBehaviour[10460] name=''
- MonoBehaviour[10465] name=''
## assets/scene_02_qy_final.bundle
- bytes=41986809 sha256=891951ecd2d606ef53e5c26932b9c5f9f8b25de5e9a465f0c629af8c5b32544c objects=15353 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 227, 'Texture2D': 91, 'Mesh': 814, 'Shader': 7, 'AnimationClip': 2, 'AnimatorController': 1, 'MonoScript': 16, 'Flare': 1, 'LightProbes': 1, 'LightingSettings': 1, 'MonoBehaviour': 425, 'GameObject': 3665, 'Transform': 3665, 'Camera': 2, 'MeshRenderer': 2301, 'MeshFilter': 2302, 'Skybox': 1, 'MeshCollider': 833, 'BoxCollider': 7, 'Animator': 2, 'RenderSettings': 1, 'Light': 1, 'LensFlare': 1, 'SkinnedMeshRenderer': 2, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'ParticleSystem': 87, 'ParticleSystemRenderer': 87, 'LODGroup': 805, 'LightProbeGroup': 1}
- MonoScript[1144] name=''
- MonoScript[1145] name=''
- MonoScript[1146] name=''
- MonoScript[1147] name=''
- MonoScript[1148] name=''
- MonoScript[1149] name=''
- MonoScript[1150] name=''
- MonoScript[1151] name=''
- MonoScript[1152] name=''
- MonoScript[1153] name=''
- MonoScript[1154] name=''
- MonoScript[1155] name=''
- MonoScript[1156] name=''
- MonoScript[1157] name=''
- MonoScript[1158] name=''
- MonoScript[1159] name=''
- MonoBehaviour[1163] name=''
- MonoBehaviour[1164] name=''
- MonoBehaviour[14930] name=''
- MonoBehaviour[14931] name=''
- MonoBehaviour[14932] name=''
- MonoBehaviour[14933] name=''
- MonoBehaviour[14934] name=''
- MonoBehaviour[14935] name=''
- MonoBehaviour[14936] name=''
- MonoBehaviour[14937] name=''
- MonoBehaviour[14938] name=''
- MonoBehaviour[14939] name=''
- MonoBehaviour[14940] name=''
- MonoBehaviour[14941] name=''
- MonoBehaviour[14942] name=''
- MonoBehaviour[14943] name=''
- MonoBehaviour[14944] name=''
- MonoBehaviour[14945] name=''
- MonoBehaviour[14946] name=''
- MonoBehaviour[14947] name=''
- MonoBehaviour[14948] name=''
- MonoBehaviour[14949] name=''
- MonoBehaviour[14950] name=''
- MonoBehaviour[14951] name=''
- MonoBehaviour[14952] name=''
- MonoBehaviour[14953] name=''
- MonoBehaviour[14954] name=''
- MonoBehaviour[14955] name=''
- MonoBehaviour[14956] name=''
- MonoBehaviour[14957] name=''
- MonoBehaviour[14958] name=''
- MonoBehaviour[14959] name=''
- MonoBehaviour[14960] name=''
- MonoBehaviour[14961] name=''
- MonoBehaviour[14962] name=''
- MonoBehaviour[14963] name=''
- MonoBehaviour[14964] name=''
- MonoBehaviour[14965] name=''
- MonoBehaviour[14966] name=''
- MonoBehaviour[14967] name=''
- MonoBehaviour[14968] name=''
- MonoBehaviour[14969] name=''
- MonoBehaviour[14970] name=''
- MonoBehaviour[14971] name=''
- MonoBehaviour[14972] name=''
- MonoBehaviour[14973] name=''
- MonoBehaviour[14974] name=''
- MonoBehaviour[14975] name=''
- MonoBehaviour[14976] name=''
- MonoBehaviour[14977] name=''
- MonoBehaviour[14978] name=''
- MonoBehaviour[14979] name=''
- MonoBehaviour[14980] name=''
- MonoBehaviour[14981] name=''
- MonoBehaviour[14982] name=''
- MonoBehaviour[14983] name=''
- MonoBehaviour[14984] name=''
- MonoBehaviour[14985] name=''
- MonoBehaviour[14986] name=''
- MonoBehaviour[14987] name=''
- MonoBehaviour[14988] name=''
- MonoBehaviour[14989] name=''
- MonoBehaviour[14990] name=''
- MonoBehaviour[14991] name=''
## assets/z10.bundle
- bytes=41562153 sha256=85e739c263fef8af713a38ea81e950d9e19b6057693ad8b0d7561a96c940ec90 objects=17762 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 2063, 'Texture2D': 207, 'Mesh': 2285, 'Shader': 5, 'Texture2DArray': 17, 'MonoScript': 4, 'GameObject': 3171, 'Transform': 3171, 'Camera': 1, 'MeshRenderer': 2276, 'MeshFilter': 2276, 'MeshCollider': 2275, 'RenderSettings': 1, 'Light': 1, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'MonoBehaviour': 4, 'Skybox': 1}
- MonoScript[4570] name=''
- MonoScript[4571] name=''
- MonoScript[4572] name=''
- MonoScript[4573] name=''
- MonoBehaviour[17755] name=''
- MonoBehaviour[17756] name=''
- MonoBehaviour[17758] name=''
- MonoBehaviour[17759] name=''
## assets/z13.bundle
- bytes=33459358 sha256=c895eecf4bfac67c61942bf09594e1a9edfeded0b841436c3872acf95e2bf31b objects=8602 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 884, 'Texture2D': 253, 'Mesh': 1101, 'Shader': 3, 'Texture2DArray': 17, 'MonoScript': 3, 'Cubemap': 1, 'GameObject': 1525, 'Transform': 1525, 'Camera': 1, 'MeshRenderer': 1093, 'MeshFilter': 1093, 'MeshCollider': 1093, 'RenderSettings': 1, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'Skybox': 1, 'MonoBehaviour': 3, 'Light': 1}
- MonoScript[2252] name=''
- MonoScript[2253] name=''
- MonoScript[2254] name=''
- MonoBehaviour[8594] name=''
- MonoBehaviour[8595] name=''
- MonoBehaviour[8601] name=''
## assets/shader.bundle
- bytes=23665545 sha256=7874d2d9ca4761579109c9d05650272514a25127e5f05c44f397fc7c84b26b9e objects=118 types={'Shader': 114, 'Material': 1, 'AssetBundle': 1, 'Texture2D': 1, 'ShaderVariantCollection': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lingxiao_audio.bundle
- bytes=17961592 sha256=a60d938e240e4072ca3b65b993389b00fafc3f46602166c14d354617961d647c objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/native_guiwang4.bundle
- bytes=17289466 sha256=24abab2a575f4cd90177ce7659ce768c927dd48f830da198b6f1c310e4dccabb objects=37248 types={'GameObject': 13041, 'MeshRenderer': 3032, 'Mesh': 376, 'Transform': 13041, 'MeshFilter': 3032, 'Animation': 1807, 'ParticleSystem': 612, 'TrailRenderer': 568, 'AnimationClip': 252, 'ParticleSystemRenderer': 612, 'Texture2D': 155, 'Material': 439, 'SkinnedMeshRenderer': 40, 'AnimatorController': 64, 'Animator': 123, 'Shader': 3, 'TextAsset': 43, 'Light': 4, 'Avatar': 3, 'AssetBundle': 1}
- TextAsset[2261] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2448] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2588] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2785] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2947] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3108] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3163] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4039] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4417] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4737] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4921] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6236] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7824] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7894] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[10852] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[11026] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[11503] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[11737] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[12175] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[16564] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17246] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17413] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[18714] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[18970] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[19592] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[22974] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[23133] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[25671] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[26337] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[27145] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[27513] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[27765] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[28278] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[31803] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[31877] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[33922] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[33978] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[34542] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[35066] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[35346] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[35818] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[36823] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[37167] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/native_treasures4.bundle
- bytes=17014184 sha256=6453f7df63c9a6d7de9dc84f62759888afa585374d68d8c9ad993dd287634282 objects=17894 types={'ParticleSystem': 1543, 'MeshFilter': 646, 'Transform': 5669, 'GameObject': 5669, 'Animation': 648, 'TrailRenderer': 311, 'ParticleSystemRenderer': 1543, 'Mesh': 387, 'MeshRenderer': 646, 'AnimationClip': 126, 'Material': 452, 'Animator': 52, 'TextAsset': 20, 'Texture2D': 116, 'AnimatorController': 7, 'SkinnedMeshRenderer': 52, 'Shader': 3, 'Avatar': 3, 'AssetBundle': 1}
- TextAsset[164] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[170] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[617] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[753] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1571] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3143] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3268] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5372] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8030] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8293] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9139] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[10220] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[12150] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[12200] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[14586] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[15138] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[16445] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17095] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17441] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17789] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/qingyun_native4.bundle
- bytes=15096530 sha256=fd4e631a503ed543cda012e174e4215b50e60953d830ee01403f91800b60a00a objects=15465 types={'MeshFilter': 1537, 'GameObject': 4751, 'ParticleSystemRenderer': 371, 'Transform': 4751, 'MeshRenderer': 1537, 'Mesh': 378, 'Material': 399, 'ParticleSystem': 371, 'Texture2D': 121, 'Animation': 611, 'TrailRenderer': 354, 'AnimationClip': 176, 'TextAsset': 25, 'AnimatorController': 36, 'Animator': 44, 'Shader': 2, 'AssetBundle': 1}
- TextAsset[333] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[348] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[726] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1544] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2004] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2324] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2962] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3154] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3958] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4523] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5588] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6942] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9013] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9510] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9556] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9724] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[10077] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[10228] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[10848] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[11945] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[12209] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[13144] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[13270] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[13583] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[14693] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/legacy_treasure_skills.bundle
- bytes=15030267 sha256=0d8bc48543d71a116a4560e0e3c96055b4901e50c8ca97561e30af142d81a477 objects=58171 types={'GameObject': 18776, 'ParticleSystemRenderer': 5568, 'MeshRenderer': 2068, 'Transform': 18776, 'ParticleSystem': 5568, 'TrailRenderer': 1800, 'Animation': 2420, 'SkinnedMeshRenderer': 144, 'MeshFilter': 2068, 'Animator': 144, 'Mesh': 167, 'Shader': 2, 'Material': 378, 'AnimationClip': 121, 'Texture2D': 110, 'AudioSource': 48, 'AudioClip': 6, 'AnimatorController': 3, 'AssetBundle': 1, 'Avatar': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/native_tianyin4.bundle
- bytes=13166883 sha256=c7cd7923a26071fe23c0c861c4156d761060b6a9d007048cfe6dcec078c047d9 objects=9672 types={'ParticleSystemRenderer': 604, 'GameObject': 2660, 'Animation': 298, 'ParticleSystem': 604, 'MeshRenderer': 636, 'Animator': 58, 'MeshFilter': 652, 'Texture2D': 125, 'AnimatorController': 44, 'Transform': 2660, 'Mesh': 408, 'Material': 480, 'TextAsset': 48, 'AnimationClip': 214, 'TrailRenderer': 174, 'Shader': 3, 'Avatar': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2}
- TextAsset[63] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[210] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[261] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[343] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[351] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[471] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[510] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[852] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1086] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1433] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1531] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1560] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1616] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1692] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2009] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2268] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2441] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2661] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2677] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2752] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2992] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3005] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3360] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3668] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3829] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3833] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4122] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5152] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5172] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5263] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5632] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5779] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6664] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6855] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6921] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7035] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7081] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7085] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7572] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7577] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7992] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8014] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8556] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8611] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8878] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[8978] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9486] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9640] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/native_qingyun5.bundle
- bytes=11666749 sha256=4dcf0a43faed56784dfaafe47063d75e8e8f60a0d770040cf91e262464b711f6 objects=21900 types={'ParticleSystem': 207, 'Transform': 6949, 'Material': 436, 'GameObject': 6949, 'Animation': 523, 'MeshRenderer': 2924, 'MeshFilter': 2924, 'ParticleSystemRenderer': 207, 'Mesh': 443, 'Animator': 38, 'AnimationClip': 133, 'Texture2D': 88, 'TextAsset': 16, 'TrailRenderer': 20, 'Shader': 3, 'AnimatorController': 37, 'Light': 2, 'AssetBundle': 1}
- TextAsset[388] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1103] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3978] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5067] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5072] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5602] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6687] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7133] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[9026] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[10161] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[11184] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[16117] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17447] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[17651] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[19675] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[19936] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_fourmaps_10650_01.bundle
- bytes=11001005 sha256=b693ef71cc97d939b03dcc35ab0b46eadb122d1739f57e943244a9ae237fc143 objects=224 types={'AnimationClip': 55, 'Transform': 80, 'GameObject': 80, 'SkinnedMeshRenderer': 1, 'Mesh': 1, 'Texture2D': 1, 'Shader': 1, 'Animator': 1, 'AssetBundle': 1, 'Material': 1, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7768_01.bundle
- bytes=10848059 sha256=0d1d4527dea11d306469e1ddd7b5755d1eef70f0254dc4ea9671e08f33219ee2 objects=224 types={'GameObject': 80, 'Transform': 80, 'AnimationClip': 55, 'SkinnedMeshRenderer': 1, 'Shader': 1, 'AssetBundle': 1, 'Material': 1, 'Avatar': 1, 'Mesh': 1, 'Animator': 1, 'Texture2D': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/navmesh_navmesh_scene_03_tys.bundle
- bytes=9894561 sha256=0909b99fb59292416bd200b5584f691f7fba088f262add8f764031679ff6a4ab objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/navmesh_navmesh_scene_05_swzz.bundle
- bytes=9857989 sha256=385cab849533a00e84e787bed6cfe70ca39dac407f80ed44b38448edd6a5ac16 objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/navmesh_navmesh_scene_06_mhsd.bundle
- bytes=9740010 sha256=7ddefc2ca601f2b5ca8cf6b7fa891dd5bc5e7e6fc4c6fd38b9a856951dd22b1b objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/native_tianyin5.bundle
- bytes=9468676 sha256=839188a6d49d158e9c45200de4c2683497e5fc1b3c63529fdf8ebab72f08f9d3 objects=8370 types={'Transform': 2246, 'GameObject': 2246, 'Animation': 271, 'AnimationClip': 199, 'MeshFilter': 924, 'TrailRenderer': 64, 'MeshRenderer': 924, 'Texture2D': 81, 'ParticleSystemRenderer': 192, 'Mesh': 463, 'Material': 494, 'ParticleSystem': 192, 'TextAsset': 12, 'AnimatorController': 30, 'Shader': 3, 'Animator': 26, 'Light': 2, 'AssetBundle': 1}
- TextAsset[121] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1370] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2150] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2958] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3075] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3227] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4033] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4732] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5101] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5835] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6343] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[7477] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/navmesh_navmesh_scene_02_qy.bundle
- bytes=9447045 sha256=d11f723d13b3055fa5180a9e7b5eb1f9e333dc08198af269ba6e03a9d2966895 objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/navmesh_navmesh_scene_04_lbs.bundle
- bytes=9421037 sha256=6435a633d29c2167f08001ae84ba31909d0d9d6b110885c5b3646233bde4d47b objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/anim_player_zx_male_shaoxia_animationclips.bundle
- bytes=9389627 sha256=ba39f9e110faaee762358247cb6e04bc4c7d78b17123985144085b4c44e1f8e9 objects=110 types={'AnimationClip': 109, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/profession_skills.bundle
- bytes=9187999 sha256=c5e20e58077826a6f2327a07333dd4c04c1fc4e8efd9895d8d9cb5806ee365f5 objects=8425 types={'GameObject': 2415, 'Transform': 2415, 'MeshFilter': 798, 'Mesh': 317, 'Shader': 2, 'Material': 397, 'MeshRenderer': 798, 'Texture2D': 60, 'AnimationClip': 118, 'ParticleSystem': 277, 'Animation': 289, 'Animator': 30, 'ParticleSystemRenderer': 277, 'TrailRenderer': 182, 'SkinnedMeshRenderer': 30, 'AudioSource': 8, 'Avatar': 2, 'AnimatorController': 3, 'Light': 2, 'AudioClip': 4, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_female_shaoxia_animationclips.bundle
- bytes=9098881 sha256=81431c406677ceb971071138cfc689244ddb3024d49763b29e8496dcfbe2b4bd objects=110 types={'AnimationClip': 109, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/character_shaoxia_m.bundle
- bytes=9045398 sha256=bab15be82b29a07b3f38ce9e3f8aeb5c418f4ab90832556e3cf1d70ed4a410cc objects=795 types={'Transform': 324, 'GameObject': 324, 'Avatar': 3, 'SkinnedMeshRenderer': 4, 'Shader': 1, 'AnimatorController': 1, 'AnimationClip': 122, 'MonoBehaviour': 4, 'Material': 1, 'Mesh': 4, 'AssetBundle': 1, 'Animator': 4, 'MonoScript': 2}
- MonoBehaviour[180] name=''
- MonoBehaviour[615] name=''
- MonoBehaviour[634] name=''
- MonoScript[642] name=''
- MonoScript[692] name=''
- MonoBehaviour[711] name=''
## assets/ui_font_simkai.bundle
- bytes=8979842 sha256=df5e2ecbd27c2d35b59c60caa6a0776ac8169baa7bfc7451888b08cc8f5fef5b objects=4 types={'Texture2D': 1, 'AssetBundle': 1, 'Font': 1, 'Material': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_login.bundle
- bytes=8973913 sha256=738f3d08b6719db508d49f47998b93b4f5ea423ca1ac2539f96c93369020c125 objects=42 types={'Sprite': 20, 'Texture2D': 21, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/native_hehuan5.bundle
- bytes=8966301 sha256=b386285c7991b4ee6615480cd0497c1257ddb439b61ba5a9af59dedabc8fad71 objects=5139 types={'GameObject': 1346, 'ParticleSystemRenderer': 333, 'Material': 223, 'MeshFilter': 422, 'Texture2D': 81, 'AnimatorController': 40, 'ParticleSystem': 333, 'MeshRenderer': 422, 'AnimationClip': 134, 'Mesh': 224, 'Transform': 1346, 'Animation': 133, 'TrailRenderer': 40, 'Animator': 36, 'Shader': 2, 'TextAsset': 23, 'AssetBundle': 1}
- TextAsset[468] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[914] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1023] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1577] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1822] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1838] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2311] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2555] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2688] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2777] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2852] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3230] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3285] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3869] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3896] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3939] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4089] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4120] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4548] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4640] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4684] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4828] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5111] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/628b13b6d2c8dc6c9c8247c81598e6ac.bundle
- bytes=8671940 sha256=525d25697dd9de0a7fe2b5ae41c7e12a5d1d3cbe2e72c7b67a7f0f0f1eb0335e objects=7159 types={'Material': 924, 'Transform': 1532, 'Mesh': 758, 'MeshFilter': 756, 'GameObject': 1532, 'MeshRenderer': 756, 'Animation': 213, 'Texture2D': 138, 'AnimationClip': 213, 'ParticleSystem': 165, 'ParticleSystemRenderer': 165, 'Shader': 2, 'SkinnedMeshRenderer': 3, 'AssetBundle': 1, 'Light': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/skill_fx_high_stage_tianyin.bundle
- bytes=8671940 sha256=525d25697dd9de0a7fe2b5ae41c7e12a5d1d3cbe2e72c7b67a7f0f0f1eb0335e objects=7159 types={'Material': 924, 'Transform': 1532, 'Mesh': 758, 'MeshFilter': 756, 'GameObject': 1532, 'MeshRenderer': 756, 'Animation': 213, 'Texture2D': 138, 'AnimationClip': 213, 'ParticleSystem': 165, 'ParticleSystemRenderer': 165, 'Shader': 2, 'SkinnedMeshRenderer': 3, 'AssetBundle': 1, 'Light': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/navmesh_navmesh_scene_01_hyc.bundle
- bytes=8551268 sha256=4e5bcaccc14a258ad8b23a84605e8f785247ff6bbe5bd1aa7aa297f0b82f3449 objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/native_guiwang5.bundle
- bytes=8474751 sha256=b574df53e985458a80d9c262d03d0e26b2bebe1cbda844dd991ceee2dec396ea objects=6128 types={'ParticleSystem': 531, 'GameObject': 1692, 'MeshFilter': 256, 'MeshRenderer': 256, 'Transform': 1692, 'TrailRenderer': 210, 'Animation': 218, 'ParticleSystemRenderer': 531, 'AnimationClip': 143, 'Material': 260, 'Animator': 11, 'Mesh': 213, 'Texture2D': 64, 'TextAsset': 24, 'Shader': 2, 'AnimatorController': 12, 'Light': 12, 'AssetBundle': 1}
- TextAsset[219] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[421] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[478] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[582] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[800] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[831] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[956] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1030] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1094] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1193] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1290] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1826] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1860] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1942] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2295] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2758] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3041] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3601] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4095] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4479] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4926] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5533] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5786] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5935] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/ui_font_fightnum_biaoti.bundle
- bytes=8468736 sha256=a12cee8c0dec97b0ae4c9eca27d2f6765ed09d9cb5c0f3dc9e6e8b2136b071a4 objects=4 types={'Font': 1, 'AssetBundle': 1, 'Texture2D': 1, 'Material': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/character_shaoxia_f.bundle
- bytes=8420422 sha256=b0a9bef40a9d11c426174f26c271cad3bd1186ccd10243aade924ee57ef6f8ed objects=797 types={'GameObject': 324, 'Transform': 324, 'Animator': 4, 'AnimationClip': 122, 'SkinnedMeshRenderer': 4, 'Mesh': 4, 'Shader': 1, 'AnimatorController': 1, 'Material': 1, 'Avatar': 3, 'MonoBehaviour': 5, 'AssetBundle': 1, 'MonoScript': 3}
- MonoBehaviour[252] name=''
- MonoBehaviour[551] name=''
- MonoBehaviour[566] name=''
- MonoBehaviour[635] name=''
- MonoScript[642] name=''
- MonoScript[694] name=''
- MonoBehaviour[748] name=''
- MonoScript[758] name=''
## assets/ui_font_sourcehansanscn-bold_10.bundle
- bytes=8077971 sha256=e334cd8856410f51625089a48b71bdc61a10e332679e6a8275a386e90ee552ac objects=4 types={'Texture2D': 1, 'AssetBundle': 1, 'Material': 1, 'Font': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_font_default.bundle
- bytes=7805631 sha256=02782101db46d4aa7520e60e54eb9cda826201a27df5d83c788391e5ac14027d objects=4 types={'Material': 1, 'Font': 1, 'Texture2D': 1, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_minimap_zx.bundle
- bytes=7636825 sha256=a513ac8cb1cfc2487492daec2eb1128d8aa8e4005df15c7e480f0d248f93ae80 objects=33 types={'Texture2D': 16, 'Sprite': 16, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/4807b115bde6c8ce05d57f6bb2a51501.bundle
- bytes=7426323 sha256=513700baa1b27d9cd060fcc67351d22f29b12b84550e6f5a87920a09d5e96b9d objects=5308 types={'Material': 762, 'Mesh': 513, 'Transform': 1064, 'MeshFilter': 512, 'MeshRenderer': 512, 'GameObject': 1064, 'ParticleSystem': 248, 'Animation': 117, 'Texture2D': 145, 'AnimationClip': 117, 'ParticleSystemRenderer': 248, 'Shader': 2, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'Light': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/skill_fx_high_stage_qingyun.bundle
- bytes=7426323 sha256=513700baa1b27d9cd060fcc67351d22f29b12b84550e6f5a87920a09d5e96b9d objects=5308 types={'Material': 762, 'Mesh': 513, 'Transform': 1064, 'MeshFilter': 512, 'MeshRenderer': 512, 'GameObject': 1064, 'ParticleSystem': 248, 'Animation': 117, 'Texture2D': 145, 'AnimationClip': 117, 'ParticleSystemRenderer': 248, 'Shader': 2, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'Light': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_male_guiwang_animationclips.bundle
- bytes=7314304 sha256=f15e459ffb0f75d277c900e20e6b64db8fa2540118d5f1775488414ba044a342 objects=69 types={'AnimationClip': 68, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_male_hehuan_animationclips.bundle
- bytes=7162181 sha256=eee5432c9b9e5c8232b848f185e77aca96ca5f5f468451e8ef196f6bd64d8803 objects=69 types={'AnimationClip': 68, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/config.bundle
- bytes=7116099 sha256=5f62620eba54c71cefa227eb7676be44068e3dab759d5d8dcc82d5ca694cf16b objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/native_hehuan4.bundle
- bytes=7115940 sha256=941085ad58e82347c2e01dfa46335a26b6c5d41f9ee3ee5422b42d13c65adc3e objects=6366 types={'Animation': 293, 'GameObject': 1924, 'Transform': 1924, 'ParticleSystemRenderer': 303, 'MeshFilter': 286, 'TrailRenderer': 270, 'Material': 250, 'AnimationClip': 181, 'ParticleSystem': 303, 'Texture2D': 66, 'MeshRenderer': 286, 'Mesh': 193, 'TextAsset': 35, 'Animator': 29, 'AnimatorController': 20, 'Shader': 2, 'AssetBundle': 1}
- TextAsset[88] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[135] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[246] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[264] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[365] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[745] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[802] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1046] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1098] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1305] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1373] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1640] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2102] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2794] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2839] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2885] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3017] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3097] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3355] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3522] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3599] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3781] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3905] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4115] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4231] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4933] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5060] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5064] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5087] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5275] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[5704] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6059] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6101] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6305] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[6360] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/4f72ed2db88de8819c0ec35bc355e43a.bundle
- bytes=7099854 sha256=69ca3f28068943a61b90dbf7652589256bdef12c637f30eea9bb51b12dfa3eea objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/1b6d75aa8be7710c37d70b748948138c.bundle
- bytes=7099750 sha256=23946a99188e776b37272507994c6e993aa4c030be070ef62bb7a923fcef3cdc objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/5c55c3175b9368117a2529eba8748dd2.bundle
- bytes=7083977 sha256=cfdf8351dbae82ee9ef3919f8c803c0968948feac23dbc7ae9b2bc494ecb706f objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/6d30f3bfee0ea3750031d5a050938a06.bundle
- bytes=7079959 sha256=e0570658a32ea4de08b658b319d4c4b067926122532c7117f11202e175fa57fb objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_yingmuwang_01.bundle
- bytes=6672600 sha256=47de5ad78c79ff93a164d879404f3a6349ad771f7cfb36f25014ce6a8cb0aeac objects=277 types={'Transform': 125, 'GameObject': 125, 'AnimationClip': 14, 'Avatar': 1, 'Mesh': 2, 'AssetBundle': 1, 'Texture2D': 2, 'AnimatorController': 1, 'Material': 2, 'Shader': 1, 'SkinnedMeshRenderer': 2, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_female_hehuan_animationclips.bundle
- bytes=6579283 sha256=c648fb23506a2d8b9712b30779df44db6fb1673475ec151e39102c3b293a294b objects=68 types={'AnimationClip': 67, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ee627401666458ca0ecec63b61cb6ce9.bundle
- bytes=6509901 sha256=709536af4ff05a2c014c0cdac32e972e7cdafc8cdfc56366905fa43e5b0c0b15 objects=106 types={'AssetBundle': 1, 'Texture2D': 52, 'Sprite': 52, 'TextAsset': 1}
- TextAsset[105] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/resource_indexes_20261018_230540/apply/400822e6c3e7188897959c9f66281abc.bundle
- bytes=6507769 sha256=1329c6c8babf4003d927843fe209e4fb5affec4a526f14c76a01a5ca2beb6c65 objects=106 types={'AssetBundle': 1, 'Texture2D': 52, 'Sprite': 52, 'TextAsset': 1}
- TextAsset[105] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/3280a07b0ed00082c0d315cfa83d0c62.bundle
- bytes=6455715 sha256=91dd6692ce22f1ff00546579fe0cbf0990215da23c2675f06416b6adc20df3ae objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/57f44985bd43556b2310327812ff72a5.bundle
- bytes=6455553 sha256=980f0b5d4b0e6c44398115f9783c6bbe24f6f12b4abbbfab7ef43591e0c27435 objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/9bb269019112c378c71fc3edf2cc7faa.bundle
- bytes=6436574 sha256=6192ced08702a0d60ba5eb360a3f62609b46063e84400fc66fe1d2ee0f092b19 objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/b4ac0d017170a30bc6fe0e24d4b9f198.bundle
- bytes=6435685 sha256=fb2d6f06425934145fd9fb6658ebc3ea85a21826c9efce2a719fd38127fc7f9e objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/a2595cb439a7346a3707663f597ebe8c.bundle
- bytes=6435324 sha256=a8cbb0cd50b9d17cc7b7b367f1edb72808506d7d3d46ace09cca99fe300611fb objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/a9902510919229aa1a20578c3c96d037.bundle
- bytes=6433532 sha256=79beb5e5f71f0fa3820bdb35736a94e9bdf86c101bf065cb49054591853c5f50 objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/aefbc2c479925f3d84ff262c2909c555.bundle
- bytes=6381369 sha256=46e00e1132bc026eef0ed5a9a45c720cbe2109dad1423aef6cb9d643bf70d0b4 objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/anim_player_zx_female_guiwang_animationclips.bundle
- bytes=6361019 sha256=402b859d9d731ac7c41d097c9be0b65b83784d92a32f02a4ab7ad92d7d93a295 objects=69 types={'AnimationClip': 68, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/d74345afd85eeb05539ab90b48d27389.bundle
- bytes=6238605 sha256=36bb8893ecf14f7ed48097bffc3caa5005d6c9cf459ca63e9f3838ba275023cb objects=5079 types={'Material': 614, 'MeshRenderer': 291, 'Transform': 1299, 'Animation': 114, 'GameObject': 1299, 'Mesh': 295, 'Texture2D': 137, 'ParticleSystem': 296, 'MeshFilter': 291, 'ParticleSystemRenderer': 296, 'AnimationClip': 114, 'Shader': 2, 'SkinnedMeshRenderer': 27, 'Light': 3, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/skill_fx_high_stage_guiwang.bundle
- bytes=6238605 sha256=36bb8893ecf14f7ed48097bffc3caa5005d6c9cf459ca63e9f3838ba275023cb objects=5079 types={'Material': 614, 'MeshRenderer': 291, 'Transform': 1299, 'Animation': 114, 'GameObject': 1299, 'Mesh': 295, 'Texture2D': 137, 'ParticleSystem': 296, 'MeshFilter': 291, 'ParticleSystemRenderer': 296, 'AnimationClip': 114, 'Shader': 2, 'SkinnedMeshRenderer': 27, 'Light': 3, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/371544c303ed36cea3df4a9d610a2ade.bundle
- bytes=6206623 sha256=38640aca2e14c8ba5144a1dd5e6cba0ee28722b6ef2964f8a1c4749defdbde2e objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/ui_font_simhei.bundle
- bytes=6186218 sha256=4341887cd19433c14e3278c7ce63eadc5492777a59afbc39be84861fb75e13d6 objects=4 types={'AssetBundle': 1, 'Font': 1, 'Material': 1, 'Texture2D': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_font_fightnum_chengxu1.bundle
- bytes=6184668 sha256=261b676453bc8a9816832fcd640728efc5ef43c4851515d2249a994d93cdfb70 objects=4 types={'Font': 1, 'Texture2D': 1, 'Material': 1, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mapui_z10.bundle
- bytes=6059896 sha256=bdd2438fcb5c93d897dbabd7ef7e5fe5f9a438ac9c1eaeaae2e8e03846652c2b objects=7 types={'Sprite': 3, 'Texture2D': 3, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mapui_z7.bundle
- bytes=5969507 sha256=cfd3dbca2e813276c469d27aa619a2b2d2cbb024d60215e5a8ef3c4a74db762c objects=7 types={'Texture2D': 3, 'Sprite': 3, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mapui_z8.bundle
- bytes=5460134 sha256=7bf344dd5c8d521e690d64eff2408f517327aa56fa8a942313b175627f1b3a7d objects=7 types={'Sprite': 3, 'AssetBundle': 1, 'Texture2D': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_male_tianyin_animationclips.bundle
- bytes=5411140 sha256=01d2d51cf35ea01228e8a2ed68a437c5c8b3779884e5672d66ab10d1a054b31a objects=48 types={'AnimationClip': 47, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22355_01.bundle
- bytes=5385446 sha256=b59debbeeca292e1e930e62706cf982f0db7d1a6e8e99e31c932d748c6308796 objects=285 types={'Transform': 129, 'GameObject': 129, 'AnimationClip': 14, 'Texture2D': 2, 'Animator': 1, 'Avatar': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'Shader': 1, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/script_lib.bundle
- bytes=5339146 sha256=d92f6767ab40cbdc25bca30fe1f58a204c5f2b6913696c86d25e59ea6e5f1dfe objects=2 types={'AssetBundle': 1, 'TextAsset': 1}
- TextAsset[1] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_lingxiao_22354_01.bundle
- bytes=5316298 sha256=6594fd6ea732c3a9e8503e0d9808218f0ae8f6f43d9f159d2f6ef3ae86509936 objects=289 types={'Transform': 131, 'GameObject': 131, 'AnimationClip': 14, 'Texture2D': 2, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1, 'Material': 2, 'Avatar': 1, 'Animator': 1, 'AssetBundle': 1, 'Shader': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_female_tianyin_animationclips.bundle
- bytes=5241508 sha256=7a57ea887c6b07ebd70851d9dafbf5401aa70cc80f150d712b81fe931ba2dcb0 objects=48 types={'AnimationClip': 47, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_guidiewang_01.bundle
- bytes=5219231 sha256=eb81a1cc1165525b588f226400f95c5a7fb4915595ae563945728f33851ff28c objects=265 types={'Transform': 117, 'GameObject': 117, 'AnimationClip': 14, 'Texture2D': 3, 'Mesh': 3, 'Avatar': 1, 'SkinnedMeshRenderer': 3, 'AnimatorController': 1, 'Material': 3, 'AssetBundle': 1, 'Shader': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_female_qingyun_animationclips.bundle
- bytes=5178429 sha256=c30c200ed07316a5bfa5efc9651c7deb60671da3c762a124a5d53ec43923782a objects=44 types={'AnimationClip': 43, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/anim_player_zx_male_qingyun_animationclips.bundle
- bytes=5159774 sha256=cb0ecb0e8371169030f44df0cb8658cf1b7f7718f1a418fedfacfe2385c70cdf objects=44 types={'AnimationClip': 43, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10641_01.bundle
- bytes=5028706 sha256=3ee6246452ecc971c5db253c41026840ae36c176c8f4b1ba9db4a8fd36a3b3fa objects=184 types={'AnimationClip': 29, 'Texture2D': 2, 'GameObject': 71, 'Transform': 71, 'Shader': 1, 'AnimatorController': 1, 'Animator': 1, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'Avatar': 1, 'Mesh': 2, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_19675_01.bundle
- bytes=4893438 sha256=047ee73b06afdcd713aca963d4bb0df88d92fdf7c2f1bbe41a9fcade9d312dd9 objects=185 types={'GameObject': 67, 'AnimationClip': 34, 'Transform': 67, 'SkinnedMeshRenderer': 3, 'Mesh': 3, 'Material': 3, 'AnimatorController': 1, 'Shader': 1, 'Avatar': 1, 'AssetBundle': 1, 'Animator': 1, 'Texture2D': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8133_01.bundle
- bytes=4888845 sha256=ae6183309648c20c10b19fb6661f31c02323cbf85402617137496b8ed0012ded objects=184 types={'AnimationClip': 29, 'AnimatorController': 1, 'Transform': 71, 'Mesh': 2, 'GameObject': 71, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Material': 2, 'AssetBundle': 1, 'Animator': 1, 'Avatar': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10642_01.bundle
- bytes=4884465 sha256=c89c163ae6416f5fbfa60cd2b7add54de3e60265fe331a025e95fbbdf16e84eb objects=184 types={'GameObject': 71, 'Transform': 71, 'AnimationClip': 29, 'Mesh': 2, 'Animator': 1, 'Shader': 1, 'Material': 2, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'Avatar': 1, 'Texture2D': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10643_01.bundle
- bytes=4816714 sha256=fbd5ad767913f5c75861956f8e5590f639662fe4dd16ee5a2657b88fc2f7ebb3 objects=184 types={'Mesh': 2, 'Transform': 71, 'GameObject': 71, 'AnimationClip': 29, 'Animator': 1, 'Material': 2, 'Shader': 1, 'Avatar': 1, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'AnimatorController': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7764_01.bundle
- bytes=4752419 sha256=f2d549336316fa5b297448a935c120745d0f971c39810afa2dce4046ea453c76 objects=233 types={'Transform': 96, 'Material': 3, 'GameObject': 96, 'AnimationClip': 24, 'Mesh': 3, 'Texture2D': 3, 'Animator': 1, 'Avatar': 1, 'Shader': 1, 'SkinnedMeshRenderer': 3, 'AssetBundle': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_31556_01.bundle
- bytes=4603359 sha256=54f68086b5620101207005bc7235c0212d6a121a6a545c1f0a445b1c08f932ea objects=257 types={'Transform': 115, 'GameObject': 115, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'Avatar': 1, 'Texture2D': 2, 'AnimationClip': 14, 'Material': 2, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10647_01.bundle
- bytes=4513870 sha256=cba1abcde1b7af27b2945a95936839748643a7d8b98b5c3cda2476cd7691ee08 objects=178 types={'GameObject': 64, 'AnimationClip': 37, 'AnimatorController': 1, 'Transform': 64, 'Avatar': 1, 'Animator': 1, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'Shader': 1, 'AssetBundle': 1, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10649_01.bundle
- bytes=4507241 sha256=6edf259b05dd911ea7b17661455a19813f86943d3c77d6bd89b5dd97c30bf84c objects=178 types={'Transform': 64, 'AnimationClip': 37, 'AnimatorController': 1, 'GameObject': 64, 'SkinnedMeshRenderer': 2, 'Avatar': 1, 'Texture2D': 2, 'Shader': 1, 'Animator': 1, 'AssetBundle': 1, 'Mesh': 2, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/effect_player_guiwang.bundle
- bytes=4417167 sha256=b44d7bd1b50252f5c6494cb3b326c87bfc641a3512744f8e9b4df1aca0053607 objects=3893 types={'GameObject': 1016, 'Transform': 1016, 'AnimatorController': 16, 'ParticleSystem': 595, 'Material': 362, 'Texture2D': 128, 'ParticleSystemRenderer': 595, 'TrailRenderer': 6, 'MonoBehaviour': 35, 'SkinnedMeshRenderer': 24, 'Mesh': 22, 'AnimationClip': 20, 'MeshRenderer': 16, 'MeshFilter': 16, 'MonoScript': 2, 'Shader': 6, 'Animator': 16, 'AssetBundle': 1, 'Animation': 1}
- MonoBehaviour[23] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[172] name=''
- MonoBehaviour[192] name=''
- MonoScript[352] name=''
- MonoBehaviour[529] name=''
- MonoBehaviour[630] name=''
- MonoBehaviour[632] name=''
- MonoBehaviour[755] name=''
- MonoBehaviour[988] name=''
- MonoBehaviour[1069] name=''
- MonoBehaviour[1144] name=''
- MonoBehaviour[1199] name=''
- MonoBehaviour[1322] name=''
- MonoBehaviour[1396] name=''
- MonoBehaviour[1492] name=''
- MonoBehaviour[1523] name=''
- MonoBehaviour[1649] name=''
- MonoBehaviour[1808] name=''
- MonoBehaviour[2037] name=''
- MonoBehaviour[2157] name=''
- MonoBehaviour[2195] name=''
- MonoBehaviour[2381] name=''
- MonoBehaviour[2638] name=''
- MonoScript[2661] name=''
- MonoBehaviour[2716] name=''
- MonoBehaviour[3048] name=''
- MonoBehaviour[3094] name=''
- MonoBehaviour[3138] name=''
- MonoBehaviour[3162] name=''
- MonoBehaviour[3163] name=''
- MonoBehaviour[3295] name=''
- MonoBehaviour[3352] name=''
- MonoBehaviour[3411] name=''
- MonoBehaviour[3442] name=''
- MonoBehaviour[3455] name=''
## assets/ui_s.bundle
- bytes=4203147 sha256=41de320bc2d126160a23086f81524544109cb1f4ccd9a5098527cbc5ed7c3663 objects=75248 types={'MonoBehaviour': 26167, 'GameObject': 17170, 'CanvasRenderer': 14482, 'RectTransform': 17170, 'MonoScript': 46, 'CanvasGroup': 88, 'Canvas': 78, 'Animator': 4, 'PolygonCollider2D': 14, 'Animation': 15, 'Texture2D': 4, 'Sprite': 3, 'Material': 1, 'AssetBundle': 1, 'SpriteMask': 4, 'BoxCollider2D': 1}
- MonoBehaviour[0] name=''
- MonoBehaviour[2] name=''
- MonoBehaviour[5] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[15] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[18] name=''
- MonoBehaviour[19] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[22] name=''
- MonoBehaviour[26] name=''
- MonoBehaviour[27] name=''
- MonoBehaviour[29] name=''
- MonoBehaviour[30] name=''
- MonoBehaviour[34] name=''
- MonoBehaviour[39] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[44] name=''
- MonoBehaviour[46] name=''
- MonoBehaviour[51] name=''
- MonoBehaviour[52] name=''
- MonoBehaviour[54] name=''
- MonoBehaviour[55] name=''
- MonoBehaviour[56] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[62] name=''
- MonoBehaviour[67] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[73] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[77] name=''
- MonoBehaviour[78] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[86] name=''
- MonoBehaviour[90] name=''
- MonoBehaviour[92] name=''
- MonoBehaviour[93] name=''
- MonoBehaviour[94] name=''
- MonoBehaviour[102] name=''
- MonoBehaviour[104] name=''
- MonoBehaviour[105] name=''
- MonoBehaviour[110] name=''
- MonoBehaviour[112] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[117] name=''
- MonoBehaviour[118] name=''
- MonoBehaviour[122] name=''
- MonoBehaviour[125] name=''
- MonoBehaviour[127] name=''
- MonoBehaviour[128] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[134] name=''
- MonoBehaviour[135] name=''
- MonoBehaviour[136] name=''
- MonoBehaviour[137] name=''
- MonoBehaviour[145] name=''
- MonoBehaviour[146] name=''
- MonoBehaviour[150] name=''
- MonoBehaviour[153] name=''
- MonoBehaviour[154] name=''
- MonoBehaviour[155] name=''
- MonoBehaviour[156] name=''
- MonoBehaviour[157] name=''
- MonoBehaviour[158] name=''
- MonoBehaviour[166] name=''
- MonoBehaviour[168] name=''
- MonoBehaviour[171] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[175] name=''
- MonoBehaviour[177] name=''
- MonoBehaviour[178] name=''
- MonoBehaviour[179] name=''
- MonoBehaviour[180] name=''
- MonoBehaviour[181] name=''
- MonoBehaviour[188] name=''
- MonoBehaviour[192] name=''
- MonoBehaviour[193] name=''
- MonoBehaviour[197] name=''
- MonoBehaviour[208] name=''
## assets/monster_fourmaps_7758_01.bundle
- bytes=4133732 sha256=a2474afcb60057fc538774a3c4a46ed9d53397f5ecb4527ad3c9a70b7c601538 objects=202 types={'GameObject': 82, 'AnimationClip': 25, 'Transform': 82, 'Texture2D': 2, 'Mesh': 2, 'Shader': 1, 'AnimatorController': 1, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'Material': 2, 'Avatar': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_11830_01.bundle
- bytes=4118597 sha256=95957ca15af9317bc81bbfdd7450c11a2ce3139ad9b6662cb72961849a2548fd objects=202 types={'GameObject': 82, 'Transform': 82, 'AnimationClip': 25, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'Texture2D': 2, 'Mesh': 2, 'Shader': 1, 'Material': 2, 'AnimatorController': 1, 'AssetBundle': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22356_01.bundle
- bytes=4113028 sha256=de46cbf724c5548bb1519003215d351cbd30de587c6a2833a68f910699c0729c objects=247 types={'Transform': 110, 'GameObject': 110, 'AnimationClip': 14, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'Material': 2, 'AnimatorController': 1, 'Mesh': 2, 'AssetBundle': 1, 'Avatar': 1, 'Texture2D': 2, 'Shader': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/effect_player_qingyun.bundle
- bytes=3983914 sha256=64092e4bb40b4fe4c071f2e993b604d352e02f871ba711ed2193a6c9f61520e9 objects=3588 types={'ParticleSystem': 508, 'Transform': 956, 'MeshFilter': 44, 'Mesh': 48, 'ParticleSystemRenderer': 508, 'GameObject': 956, 'Material': 313, 'MeshRenderer': 44, 'MonoBehaviour': 20, 'Texture2D': 143, 'MonoScript': 3, 'SkinnedMeshRenderer': 14, 'Shader': 5, 'AnimatorController': 6, 'AnimationClip': 9, 'Animator': 9, 'AssetBundle': 1, 'Sprite': 1}
- MonoBehaviour[90] name=''
- MonoScript[250] name=''
- MonoBehaviour[272] name=''
- MonoBehaviour[333] name=''
- MonoBehaviour[361] name=''
- MonoBehaviour[672] name=''
- MonoBehaviour[830] name=''
- MonoBehaviour[925] name=''
- MonoBehaviour[983] name=''
- MonoBehaviour[1023] name=''
- MonoBehaviour[1279] name=''
- MonoBehaviour[1731] name=''
- MonoBehaviour[2127] name=''
- MonoScript[2424] name=''
- MonoBehaviour[2706] name=''
- MonoBehaviour[2851] name=''
- MonoBehaviour[2953] name=''
- MonoScript[2956] name=''
- MonoBehaviour[3015] name=''
- MonoBehaviour[3060] name=''
- MonoBehaviour[3120] name=''
- MonoBehaviour[3154] name=''
- MonoBehaviour[3443] name=''
## assets/monster_xiuluo_11794_01.bundle
- bytes=3973091 sha256=baa38af0218a806203e3c84b81cd098230e1c2bf438b32d224998b9cf72e948d objects=176 types={'GameObject': 69, 'Transform': 69, 'AnimationClip': 25, 'Texture2D': 2, 'Shader': 1, 'Animator': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'Material': 2, 'Mesh': 2, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_yinyangwang_01.bundle
- bytes=3772016 sha256=cdfbdd5d3e9ffe661ceda2282943eb2c7d1d4e1e87fffefb4c2c0a7b154083cb objects=213 types={'Transform': 93, 'Texture2D': 2, 'GameObject': 93, 'AnimationClip': 14, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'Material': 2, 'AssetBundle': 1, 'Avatar': 1, 'Shader': 1, 'AnimatorController': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/native_activebooks.bundle
- bytes=3677122 sha256=9add404095eb29c8e5c2b47f07fd43c6e1cfc10c335d2f09a1b4e55272b13474 objects=4609 types={'Material': 220, 'Transform': 1360, 'GameObject': 1360, 'TrailRenderer': 52, 'MeshRenderer': 476, 'ParticleSystemRenderer': 58, 'MeshFilter': 476, 'Animation': 212, 'ParticleSystem': 58, 'Mesh': 206, 'AnimationClip': 77, 'Texture2D': 37, 'Shader': 2, 'TextAsset': 10, 'AssetBundle': 1, 'AnimatorController': 4}
- TextAsset[1411] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1548] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2373] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[2597] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3061] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3096] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[3687] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4158] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4443] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4458] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_lingxiao_22406_01.bundle
- bytes=3621420 sha256=4d98b89b46977c5c3427c36323ad5662ad30b9c00ad5032a791d522ce590b850 objects=207 types={'Transform': 88, 'AnimationClip': 14, 'GameObject': 88, 'Mesh': 3, 'AnimatorController': 1, 'Texture2D': 3, 'Material': 3, 'AssetBundle': 1, 'Animator': 1, 'SkinnedMeshRenderer': 3, 'Shader': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/navmesh_navmesh_z8.bundle
- bytes=3611536 sha256=3c443e33625aaaeaf59d1fdfe26464444aa294bd085da74cc4a94d3dd7e38cca objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_fourmaps_7756_01.bundle
- bytes=3576327 sha256=9abf7543b9ad153e1233335cef334428028f8405ffce2ede44fd41b688b61e26 objects=182 types={'GameObject': 72, 'AnimationClip': 25, 'Avatar': 1, 'Transform': 72, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Animator': 1, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/8b5f2cf997bd8348e5fdbf9da736f3f4.bundle
- bytes=3535238 sha256=a0fa560ab07a572830e2ad0e8bb8364a633a89b3212783c726292899e0bf53df objects=2241 types={'MeshRenderer': 137, 'ParticleSystem': 173, 'Transform': 474, 'Material': 307, 'Animation': 70, 'GameObject': 474, 'ParticleSystemRenderer': 173, 'Texture2D': 87, 'MeshFilter': 137, 'AnimationClip': 70, 'Mesh': 137, 'Shader': 1, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/skill_fx_high_stage_hehuan.bundle
- bytes=3535238 sha256=a0fa560ab07a572830e2ad0e8bb8364a633a89b3212783c726292899e0bf53df objects=2241 types={'MeshRenderer': 137, 'ParticleSystem': 173, 'Transform': 474, 'Material': 307, 'Animation': 70, 'GameObject': 474, 'ParticleSystemRenderer': 173, 'Texture2D': 87, 'MeshFilter': 137, 'AnimationClip': 70, 'Mesh': 137, 'Shader': 1, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_14267_01.bundle
- bytes=3505193 sha256=463440d9c471a810780cd48c4efab8b9c568161f86697e9b9db78ccfc6250aed objects=165 types={'Transform': 67, 'GameObject': 67, 'AnimationClip': 14, 'Mesh': 3, 'Texture2D': 3, 'SkinnedMeshRenderer': 3, 'Material': 3, 'AssetBundle': 1, 'Avatar': 1, 'Shader': 1, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8022_01.bundle
- bytes=3494494 sha256=1b32d4d4447cab443d9ab7e2b0d35aca2808b8f3cc6a56c22f264c0b5541adee objects=183 types={'Transform': 75, 'AnimationClip': 20, 'GameObject': 75, 'AnimatorController': 1, 'Animator': 1, 'Texture2D': 2, 'Shader': 1, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'AssetBundle': 1, 'Avatar': 1, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8135_01.bundle
- bytes=3493748 sha256=a8a315be2d6193099dd630d2b3bdc24b953a1db2c6fe25ce76c6e39058264421 objects=183 types={'Transform': 75, 'GameObject': 75, 'AnimationClip': 20, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Mesh': 2, 'AnimatorController': 1, 'Material': 2, 'AssetBundle': 1, 'Animator': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8024_01.bundle
- bytes=3470260 sha256=ce22f69724b563dabf38b68777af06ba6923d1b3a414d41354afc48f8560852a objects=183 types={'GameObject': 75, 'AnimationClip': 20, 'Transform': 75, 'SkinnedMeshRenderer': 2, 'Material': 2, 'Animator': 1, 'AnimatorController': 1, 'Shader': 1, 'Avatar': 1, 'Mesh': 2, 'AssetBundle': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8137_01.bundle
- bytes=3469087 sha256=4664ae9217acc7f0649285db36d825c85ab399bc3889c6655c50b96f4b49620a objects=183 types={'Transform': 75, 'SkinnedMeshRenderer': 2, 'GameObject': 75, 'AnimationClip': 20, 'Animator': 1, 'Shader': 1, 'Material': 2, 'Avatar': 1, 'Mesh': 2, 'AssetBundle': 1, 'Texture2D': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8026_01.bundle
- bytes=3460802 sha256=f7e85ba4c693c91facc8b1ade3a15e3c66bb7050f712d5dceb688854ea747eda objects=160 types={'Transform': 63, 'AnimationClip': 25, 'GameObject': 63, 'AnimatorController': 1, 'Avatar': 1, 'Shader': 1, 'Animator': 1, 'Material': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'Mesh': 1, 'Texture2D': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22357_01.bundle
- bytes=3438709 sha256=f50653be70fe49c9124b0401d9f1d82c57ed4aa29462bd751ab8f9c834173f03 objects=223 types={'Transform': 98, 'GameObject': 98, 'AnimationClip': 14, 'Mesh': 2, 'Avatar': 1, 'AssetBundle': 1, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Animator': 1, 'Material': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/depend_efftext_e.bundle
- bytes=3397453 sha256=78bdf65ca1a000f474bc93f3c1bd45eedfe3e8a32cc37f1d840bdadfa40598dc objects=360 types={'Texture2D': 222, 'MeshRenderer': 23, 'Mesh': 24, 'Transform': 31, 'GameObject': 31, 'MeshFilter': 23, 'Shader': 1, 'SkinnedMeshRenderer': 1, 'Material': 2, 'AssetBundle': 1, 'AnimationClip': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8136_01.bundle
- bytes=3356386 sha256=b320bba677f8dcca21ab88e53d70d59f549a9554fd1d84ad3bb60cbf527f27f0 objects=183 types={'Transform': 75, 'GameObject': 75, 'AnimationClip': 20, 'Mesh': 2, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Material': 2, 'AssetBundle': 1, 'Avatar': 1, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8023_01.bundle
- bytes=3355807 sha256=2f2ae1b182f000dc1908d7ada40e0cca3155e926df9232e012bceb52257cf727 objects=183 types={'GameObject': 75, 'Material': 2, 'Transform': 75, 'AnimationClip': 20, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'Texture2D': 2, 'Animator': 1, 'Shader': 1, 'AssetBundle': 1, 'Avatar': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22352_01.bundle
- bytes=3348053 sha256=658f5915d749657a3b36e4926de78e130df3dd6a4f9cbd611736e1716e90ab53 objects=201 types={'Transform': 85, 'AnimationClip': 14, 'GameObject': 85, 'Avatar': 1, 'Texture2D': 3, 'Mesh': 3, 'SkinnedMeshRenderer': 3, 'AssetBundle': 1, 'Material': 3, 'Shader': 1, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/native_tongshou.bundle
- bytes=3324103 sha256=d8b21a2b94a3760edf0be47507d7a7b9fe8f737e82f3c98555082f3fbd598d43 objects=1434 types={'GameObject': 354, 'Material': 100, 'MeshRenderer': 118, 'Transform': 354, 'ParticleSystem': 84, 'Texture2D': 26, 'ParticleSystemRenderer': 84, 'Mesh': 99, 'Animation': 46, 'MeshFilter': 118, 'Shader': 3, 'AnimationClip': 33, 'TrailRenderer': 4, 'AnimatorController': 4, 'TextAsset': 4, 'AssetBundle': 1, 'Light': 2}
- TextAsset[387] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[454] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1228] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1237] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/xiuluo_loading.bundle
- bytes=3255134 sha256=81d7f750f82db61fea5ece290c1d06c224a6cc9dd6c90daef97eb602c5653a2e objects=3 types={'AssetBundle': 1, 'Texture2D': 1, 'Sprite': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_5596_01.bundle
- bytes=3251206 sha256=4e272da02274d4d119a85ca045f503e7f497f18d8609070cda472cf3197a8a6b objects=235 types={'GameObject': 104, 'Transform': 104, 'SkinnedMeshRenderer': 2, 'Material': 2, 'AnimationClip': 14, 'Shader': 1, 'Animator': 1, 'AssetBundle': 1, 'AnimatorController': 1, 'Mesh': 2, 'Texture2D': 2, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/navmesh_navmesh_z10.bundle
- bytes=3245521 sha256=0a2ed7ff81586efab940d0287fc94206020f76d5e2399ab7706da61c6db7dabd objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_antuwang_01.bundle
- bytes=3125026 sha256=67c293212cc0969d185f755ef66af7839cb6f0523d7c920eadeea15e8c84cb58 objects=187 types={'Transform': 80, 'GameObject': 80, 'AnimationClip': 14, 'Texture2D': 2, 'Mesh': 2, 'AnimatorController': 1, 'Material': 2, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Animator': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_xiuluo_11800_01.bundle
- bytes=3123876 sha256=f39c0ad82e91f33eb8c6f5e11b1fb2660dc47345aa5477a601a87e68fa1790b6 objects=245 types={'Mesh': 3, 'GameObject': 107, 'AnimationClip': 14, 'Transform': 107, 'Avatar': 1, 'Texture2D': 3, 'Animator': 1, 'Shader': 1, 'SkinnedMeshRenderer': 3, 'AssetBundle': 1, 'AnimatorController': 1, 'Material': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fenghuowang_01.bundle
- bytes=3120903 sha256=a11ea092850cc956dde94eb4d3591b7915b1300e37013c32c2b552697de0c441 objects=206 types={'Mesh': 3, 'GameObject': 88, 'Transform': 88, 'SkinnedMeshRenderer': 3, 'Texture2D': 2, 'AnimationClip': 14, 'Material': 3, 'Animator': 1, 'Avatar': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Shader': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_shawang_01.bundle
- bytes=3101813 sha256=c533e9e31bbdb700630427d54b4f6b0c662409d49be31c305ad47a57cfba18c6 objects=1927 types={'Transform': 712, 'ParticleSystemRenderer': 95, 'GameObject': 712, 'Animator': 112, 'Material': 41, 'ParticleSystem': 95, 'MeshRenderer': 11, 'Texture2D': 18, 'Shader': 3, 'AnimationClip': 40, 'Mesh': 24, 'AnimatorController': 26, 'TrailRenderer': 5, 'MeshFilter': 11, 'Animation': 18, 'Avatar': 1, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_common.bundle
- bytes=2977343 sha256=41617067ae0a26f5f792c8d61d6a4330155b3de174c4339386d04571734d60bf objects=345 types={'Texture2D': 172, 'Sprite': 172, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_font_putongwenzisdf_fallback.bundle
- bytes=2754757 sha256=0cda75148db75d2322fd895d5ddd348a38ced690afb6087529289c3adc0eadac objects=7 types={'MonoBehaviour': 2, 'Shader': 1, 'Material': 1, 'AssetBundle': 1, 'MonoScript': 1, 'Texture2D': 1}
- MonoBehaviour[0] name=''
- MonoBehaviour[3] name=''
- MonoScript[5] name=''
## assets/monster_fourmaps_7762_01.bundle
- bytes=2749714 sha256=7bcbc15a7e330f3092fa6697a4575f828aa28ced9b14f4e79c07daba2410268e objects=191 types={'Avatar': 1, 'GameObject': 82, 'AnimationClip': 14, 'Transform': 82, 'Shader': 1, 'Texture2D': 2, 'Mesh': 2, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'Material': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10698_01.bundle
- bytes=2748205 sha256=4a3e4a1c9a2caab13058b5ac6bbaff907b53fcbe2167b6fb51a8a0e644db368d objects=191 types={'Transform': 82, 'Avatar': 1, 'GameObject': 82, 'AnimationClip': 14, 'Material': 2, 'Animator': 1, 'Shader': 1, 'Texture2D': 2, 'Mesh': 2, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_moneyzhanling.bundle
- bytes=2742133 sha256=4becd454405d130be4b5bfbde2ecb0d37d68e80da2ba8f6ef2128842a2b6e09e objects=19 types={'Texture2D': 9, 'Sprite': 9, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/navmesh_navmesh_z7.bundle
- bytes=2740042 sha256=2983ae4101c65868873d39b1824ee248637f8309ae6b4ad29235316a3a872fe7 objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_fourmaps_10701_01.bundle
- bytes=2716356 sha256=0ca13489e0104b0bc9b1fe74deadd934203631d2d7297bfee2dfc1b779568c78 objects=183 types={'GameObject': 78, 'AnimationClip': 14, 'Transform': 78, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'Material': 2, 'Animator': 1, 'Shader': 1, 'Mesh': 2, 'AssetBundle': 1, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22408_01.bundle
- bytes=2695123 sha256=2ad3877e29581236e0062dc5bdd5a40e33b3f4b88a7406f935f8e241bb33b2d4 objects=195 types={'GameObject': 84, 'Transform': 84, 'AnimationClip': 14, 'Avatar': 1, 'Material': 2, 'Mesh': 2, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'AnimatorController': 1, 'Shader': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8151_01.bundle
- bytes=2671158 sha256=c42a406d0211a6b9906dea00c166eea7480f9fff4b058cb3f579496ccafb5c03 objects=188 types={'GameObject': 77, 'Transform': 77, 'AnimationClip': 17, 'SkinnedMeshRenderer': 3, 'Texture2D': 3, 'Material': 3, 'Shader': 1, 'Avatar': 1, 'Mesh': 3, 'AssetBundle': 1, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_falianwang_01.bundle
- bytes=2666367 sha256=75371f03fde4297090d8b2365b7de2c59436d62a7da943e1d6903048d14220ab objects=175 types={'Transform': 74, 'Mesh': 2, 'GameObject': 74, 'AnimationClip': 14, 'Material': 2, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'Texture2D': 2, 'AnimatorController': 1, 'Shader': 1, 'Animator': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8152_01.bundle
- bytes=2664789 sha256=822001756ce905b3e40cb1c2683ba1844c3af61d1c450fa8a391817fdc325cf8 objects=188 types={'GameObject': 77, 'Transform': 77, 'AnimationClip': 17, 'Material': 3, 'Texture2D': 3, 'AnimatorController': 1, 'Shader': 1, 'Avatar': 1, 'SkinnedMeshRenderer': 3, 'Mesh': 3, 'Animator': 1, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8153_01.bundle
- bytes=2664051 sha256=cac2856c9477d6525e50d23b69892d1b475d8512c6d7a9cacad1988eda8723b6 objects=188 types={'GameObject': 77, 'Transform': 77, 'Animator': 1, 'AnimationClip': 17, 'Texture2D': 3, 'Material': 3, 'Shader': 1, 'Avatar': 1, 'Mesh': 3, 'AssetBundle': 1, 'AnimatorController': 1, 'SkinnedMeshRenderer': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8157_01.bundle
- bytes=2663620 sha256=29664efd9f395f6c9aecba2b61744de5c5d8661626ac7076c2eea6d87ce728d1 objects=188 types={'GameObject': 77, 'Material': 3, 'Transform': 77, 'Animator': 1, 'AnimationClip': 17, 'SkinnedMeshRenderer': 3, 'Texture2D': 3, 'Shader': 1, 'Avatar': 1, 'AnimatorController': 1, 'Mesh': 3, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8154_01.bundle
- bytes=2661452 sha256=180e8675ea18d53802e38c9baeef86f94d9a57db084b2de64af05fdd0eec78dc objects=188 types={'GameObject': 77, 'AnimationClip': 17, 'Transform': 77, 'Material': 3, 'Texture2D': 3, 'Shader': 1, 'Avatar': 1, 'SkinnedMeshRenderer': 3, 'Mesh': 3, 'AssetBundle': 1, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8156_01.bundle
- bytes=2660908 sha256=08b7239dca21e099e814096517e5e4241bf073661ac1ab41a159db8e58387be5 objects=188 types={'Transform': 77, 'GameObject': 77, 'AnimationClip': 17, 'Animator': 1, 'Material': 3, 'Texture2D': 3, 'SkinnedMeshRenderer': 3, 'Shader': 1, 'Avatar': 1, 'Mesh': 3, 'AssetBundle': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8150_01.bundle
- bytes=2658910 sha256=3986c6c0cf69a36d7cb2b8e9ddfcb8be2700449b9634b6bb8a82e5263ffcb2b6 objects=188 types={'GameObject': 77, 'Transform': 77, 'AnimationClip': 17, 'Texture2D': 3, 'Shader': 1, 'Avatar': 1, 'AnimatorController': 1, 'Mesh': 3, 'AssetBundle': 1, 'Animator': 1, 'Material': 3, 'SkinnedMeshRenderer': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8155_01.bundle
- bytes=2657518 sha256=c8a0066aa29b8d80af043a391006f559306c79ff5a31424a0aa9f2db7a1c3503 objects=188 types={'Transform': 77, 'GameObject': 77, 'AnimationClip': 17, 'Texture2D': 3, 'Material': 3, 'AnimatorController': 1, 'Shader': 1, 'SkinnedMeshRenderer': 3, 'Avatar': 1, 'Mesh': 3, 'AssetBundle': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_11699_01.bundle
- bytes=2656839 sha256=6ac7c433313bb502efb569efb6ffce7203345180831a594fce604859e1cf25d9 objects=188 types={'GameObject': 77, 'Material': 3, 'Transform': 77, 'AnimationClip': 17, 'SkinnedMeshRenderer': 3, 'Texture2D': 3, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Animator': 1, 'Mesh': 3, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/navmesh_navmesh_z11.bundle
- bytes=2621639 sha256=84f6619d14eaa7a43ddc53c5910a58d2046d11ffb4d62f83361ae12499c7cb73 objects=2 types={'TextAsset': 1, 'AssetBundle': 1}
- TextAsset[0] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_fourmaps_11697_01.bundle
- bytes=2620141 sha256=ec5a843029e7711c3b43b00596dc4e3615a0661e1e65833492f448cdb44f48ce objects=163 types={'GameObject': 68, 'Texture2D': 2, 'Animator': 1, 'Transform': 68, 'Material': 2, 'AnimationClip': 14, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Avatar': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Mesh': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10646_01.bundle
- bytes=2603854 sha256=c2efed2d5f690c33929fedecdb52e7a5993c2ebcf4de126264a685b783c23c0b objects=164 types={'AnimationClip': 25, 'GameObject': 65, 'Texture2D': 1, 'Transform': 65, 'Mesh': 1, 'Shader': 1, 'AnimatorController': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'Avatar': 1, 'Material': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22405_01.bundle
- bytes=2590110 sha256=cb8f6ce8d6faa8d97c8063739ca786e0ef2eaa31e0370f517e95f853f16cc856 objects=157 types={'GameObject': 65, 'Transform': 65, 'AnimationClip': 14, 'Texture2D': 2, 'Animator': 1, 'Material': 2, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'Avatar': 1, 'Mesh': 2, 'Shader': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_11698_01.bundle
- bytes=2564659 sha256=78ef5d894e4ab106769c93c58be174c9e77e2ec1f3779a2ab560baee3e2f57c8 objects=154 types={'Transform': 62, 'GameObject': 62, 'Mesh': 2, 'AnimationClip': 17, 'Avatar': 1, 'Material': 2, 'SkinnedMeshRenderer': 2, 'Texture2D': 2, 'Shader': 1, 'AssetBundle': 1, 'AnimatorController': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_40755_01.bundle
- bytes=2540629 sha256=08fe1191c9238c6544d0a6f4aea70e200d1eb51181301eef9bd0186def5513d0 objects=245 types={'Transform': 113, 'SkinnedMeshRenderer': 2, 'GameObject': 113, 'Shader': 1, 'Mesh': 2, 'AnimationClip': 6, 'Texture2D': 2, 'AssetBundle': 1, 'Animator': 1, 'Material': 2, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22360_01.bundle
- bytes=2531718 sha256=16cc935bb4335497bc18f3509225c1a54e3108f351bae677dc8f4f952de38357 objects=157 types={'GameObject': 63, 'Transform': 63, 'Mesh': 3, 'AnimationClip': 14, 'Material': 3, 'Texture2D': 3, 'SkinnedMeshRenderer': 3, 'AssetBundle': 1, 'AnimatorController': 1, 'Shader': 1, 'Avatar': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_23163_01.bundle
- bytes=2530706 sha256=a03117a1471560ed03084aa1e39827fb6ec8001edea705ed39703d7e9873914a objects=251 types={'Avatar': 1, 'Transform': 116, 'GameObject': 116, 'Mesh': 2, 'Shader': 1, 'Material': 2, 'AnimationClip': 6, 'AssetBundle': 1, 'AnimatorController': 1, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_06_mhsd_final_light_01_mhsd.bundle
- bytes=2526655 sha256=4032eb6107ff1cc067667c63fe401182faab6f5af224a0c68068713a4a9afff8 objects=4 types={'Cubemap': 1, 'AssetBundle': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_06_mhsd_final_light_02_mhsd.bundle
- bytes=2523596 sha256=eae01e9e44c27ac384a87f596ab0f86dce464af4c94252965806a1f6f7045a95 objects=4 types={'Texture2D': 2, 'AssetBundle': 1, 'Cubemap': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8025_01.bundle
- bytes=2509481 sha256=9b6ddab50aa4c1f2bc2d85f1a360419726c834a70b1767cd58a801b8303dfa63 objects=221 types={'AnimationClip': 14, 'Transform': 99, 'AnimatorController': 1, 'GameObject': 99, 'Texture2D': 1, 'Shader': 1, 'Avatar': 1, 'AssetBundle': 1, 'Mesh': 1, 'Material': 1, 'Animator': 1, 'SkinnedMeshRenderer': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8448_01.bundle
- bytes=2464818 sha256=debf6a46c181566eec675585b94a1d7442daa6e3b129d913c39108366389cded objects=186 types={'Transform': 80, 'GameObject': 80, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'AnimationClip': 14, 'Shader': 1, 'Texture2D': 1, 'Material': 2, 'AnimatorController': 1, 'AssetBundle': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_03_tys_final_light_01_tys.bundle
- bytes=2432538 sha256=0c36949ee31e1d281a37b32d66897aecbe906d86042a48ef92f64d587abb3b8e objects=4 types={'Texture2D': 2, 'AssetBundle': 1, 'Cubemap': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_03_tys_final_light_02_tys.bundle
- bytes=2423361 sha256=72499e3a84fe76b88b744090880cb7ca0d96cf77bf9c511b7bf0c3a5ce2f3c29 objects=4 types={'Texture2D': 2, 'AssetBundle': 1, 'Cubemap': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7765_01.bundle
- bytes=2406683 sha256=0b638bdee39947df28eb21732879ba1ef3c6af57a8c6e21585da6b7a90501cce objects=179 types={'GameObject': 78, 'Mesh': 1, 'Transform': 78, 'Animator': 1, 'AnimationClip': 14, 'Material': 1, 'Shader': 1, 'SkinnedMeshRenderer': 1, 'Avatar': 1, 'AssetBundle': 1, 'AnimatorController': 1, 'Texture2D': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_02_qy_final_light_01_qy.bundle
- bytes=2403601 sha256=ded21c23b219c22f136570383f03dc8b75418a1fd45c22286b8e40f156976ae0 objects=4 types={'AssetBundle': 1, 'Cubemap': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10700_01.bundle
- bytes=2395005 sha256=fbe5d1319d1f4ee20869b0fff7264f938449ee1e3b9d4433917540ecabf4528e objects=197 types={'Transform': 83, 'AnimationClip': 14, 'GameObject': 83, 'Material': 3, 'Avatar': 1, 'Texture2D': 3, 'Mesh': 3, 'SkinnedMeshRenderer': 3, 'Shader': 1, 'Animator': 1, 'AssetBundle': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_font_minijianpangwa.bundle
- bytes=2391023 sha256=d20a5249bb80a5df0a33a4b15b834b69d7719bb6d0730e44d95081c3dcf26d83 objects=4 types={'Texture2D': 1, 'AssetBundle': 1, 'Material': 1, 'Font': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_11522_01.bundle
- bytes=2387980 sha256=6b9717a38645ab319886aaacca11e375b018d0fbcf0a175e226ddad662665309 objects=197 types={'Transform': 83, 'GameObject': 83, 'SkinnedMeshRenderer': 3, 'AnimationClip': 14, 'Animator': 1, 'Avatar': 1, 'Texture2D': 3, 'Mesh': 3, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Material': 3}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_02_qy_final_light_02_qy.bundle
- bytes=2382556 sha256=234f9fe3393c7ea99b23afbc8dd62715dcf8aea0183a177a319544e80866e410 objects=4 types={'Texture2D': 2, 'AssetBundle': 1, 'Cubemap': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10648_01.bundle
- bytes=2361294 sha256=8087a5a3ecfef9cbdffc5d52ae532fcd83c4e409a24a01c2ee07ebc32654cb52 objects=159 types={'Transform': 66, 'GameObject': 66, 'AnimationClip': 18, 'Mesh': 1, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Material': 1, 'Animator': 1, 'Texture2D': 1, 'SkinnedMeshRenderer': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8027_01.bundle
- bytes=2359188 sha256=7fe68e39d4cc20e47ff6b384390b9b9833efa454458380ba7ab86d0200a938c5 objects=163 types={'Transform': 70, 'GameObject': 70, 'AnimationClip': 14, 'Material': 1, 'Texture2D': 1, 'Shader': 1, 'AnimatorController': 1, 'Avatar': 1, 'Animator': 1, 'AssetBundle': 1, 'Mesh': 1, 'SkinnedMeshRenderer': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22351_01.bundle
- bytes=2354427 sha256=940cc22032dc5faaf887c3cf87135a3e724dc31fddbe53f506d6d6141f253dc7 objects=141 types={'GameObject': 53, 'AnimationClip': 14, 'Transform': 53, 'Mesh': 4, 'Material': 4, 'Texture2D': 4, 'AnimatorController': 1, 'Avatar': 1, 'SkinnedMeshRenderer': 4, 'AssetBundle': 1, 'Shader': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7757_01.bundle
- bytes=2289298 sha256=dfdbc5801726a526cb1a20785449278cb544c3989df205e5f3951dfa7c56ff24 objects=187 types={'Transform': 82, 'GameObject': 82, 'Texture2D': 1, 'AnimationClip': 14, 'Shader': 1, 'AssetBundle': 1, 'AnimatorController': 1, 'Material': 1, 'Avatar': 1, 'Animator': 1, 'Mesh': 1, 'SkinnedMeshRenderer': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_tianrenwang_01.bundle
- bytes=2257222 sha256=fdb91ceca284b80baf160baa8bde995044e312425cc71a22be13473eac5cc79a objects=153 types={'GameObject': 63, 'Transform': 63, 'Material': 2, 'AnimationClip': 14, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'Mesh': 2, 'AnimatorController': 1, 'Avatar': 1, 'AssetBundle': 1, 'Shader': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_04_lbs_final_light_01_lbs.bundle
- bytes=2248330 sha256=e919462acd7cc782561085760332f72088b4283e2e30f3a49bb5a3eb67e68730 objects=4 types={'Cubemap': 1, 'Texture2D': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_55968_01.bundle
- bytes=2241649 sha256=f7f19336376a022cd2107701b584831d0fec8ec26541109fbe5ebf486a82ea36 objects=275 types={'Transform': 128, 'GameObject': 128, 'SkinnedMeshRenderer': 2, 'Material': 2, 'AnimationClip': 6, 'Texture2D': 2, 'Shader': 1, 'Mesh': 2, 'Avatar': 1, 'Animator': 1, 'AssetBundle': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_01_hyc_final_light_01_hyc.bundle
- bytes=2237084 sha256=8fe7aca03c6d44fc37f4747a66ccea740e58b75ff85d11ea5efc732a1bccb740 objects=3 types={'Texture2D': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/effect_player_tianyin.bundle
- bytes=2227311 sha256=9f5fbcfcb1745caf74f49865ca22e90fa52ada769007cdb03ade08327149134a objects=2438 types={'Transform': 578, 'ParticleSystemRenderer': 436, 'GameObject': 578, 'Texture2D': 75, 'Material': 251, 'ParticleSystem': 436, 'Animator': 6, 'MeshFilter': 8, 'MonoBehaviour': 25, 'Mesh': 10, 'AnimationClip': 9, 'SkinnedMeshRenderer': 4, 'AnimatorController': 6, 'Shader': 3, 'MeshRenderer': 8, 'TrailRenderer': 3, 'AssetBundle': 1, 'MonoScript': 1}
- MonoBehaviour[47] name=''
- MonoBehaviour[50] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[64] name=''
- MonoBehaviour[797] name=''
- MonoBehaviour[933] name=''
- MonoBehaviour[1104] name=''
- MonoBehaviour[1169] name=''
- MonoBehaviour[1191] name=''
- MonoBehaviour[1314] name=''
- MonoBehaviour[1352] name=''
- MonoBehaviour[1400] name=''
- MonoBehaviour[1488] name=''
- MonoBehaviour[1575] name=''
- MonoBehaviour[1578] name=''
- MonoScript[1643] name=''
- MonoBehaviour[1672] name=''
- MonoBehaviour[1715] name=''
- MonoBehaviour[2003] name=''
- MonoBehaviour[2168] name=''
- MonoBehaviour[2187] name=''
- MonoBehaviour[2219] name=''
- MonoBehaviour[2226] name=''
- MonoBehaviour[2264] name=''
- MonoBehaviour[2294] name=''
- MonoBehaviour[2399] name=''
## assets/lightmap_scene_04_lbs_final_light_02_lbs.bundle
- bytes=2225844 sha256=faf0fb72f3bbe5458a21607d15b55e59b6428d9abe6f2fe6efd9d65b296dc600 objects=4 types={'Cubemap': 1, 'Texture2D': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8028_01.bundle
- bytes=2202198 sha256=d6989f30a8bbd050ec030957db28bf056ad8e65725605284cc1a573e62003578 objects=179 types={'Transform': 78, 'GameObject': 78, 'AnimationClip': 14, 'Animator': 1, 'Shader': 1, 'AssetBundle': 1, 'Material': 1, 'SkinnedMeshRenderer': 1, 'Avatar': 1, 'Texture2D': 1, 'Mesh': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_01_hyc_final_light_02_hyc.bundle
- bytes=2193948 sha256=90340a57f9e757b3bfdda0bd5fdf06e0d291c0598c946b3e3b1bb05dd6490230 objects=3 types={'Texture2D': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10491_01.bundle
- bytes=2192641 sha256=97b308969b8087d8f06ad95a1735836f16bd0882e92a1ee15d8e54246814f488 objects=163 types={'Transform': 66, 'GameObject': 66, 'AnimationClip': 14, 'Texture2D': 3, 'Mesh': 3, 'Shader': 1, 'AnimatorController': 1, 'Material': 3, 'Avatar': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 3, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_xiuluo_11797_01.bundle
- bytes=2158354 sha256=d5e48f423b5f6e9817eaca934bc2e2dafb97afa257e54287b5a8ebe14e5e18b5 objects=193 types={'GameObject': 83, 'AnimationClip': 14, 'Transform': 83, 'Material': 2, 'Shader': 1, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'Texture2D': 2, 'Animator': 1, 'AssetBundle': 1, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_07_fxg_final_scene_07_fxg_final.bundle
- bytes=2155136 sha256=e2a88dd48651db7d6a77cb2ad738e7bf2429e923392f1bbaca8c8e276bfe29f6 objects=4 types={'Texture2D': 2, 'AssetBundle': 1, 'Cubemap': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10669_01.bundle
- bytes=2146434 sha256=6d3e7767db30b447995459e01ad1f2e024337ff93b1c4fa2055f037280aa69b2 objects=150 types={'AnimationClip': 15, 'GameObject': 63, 'Transform': 63, 'Texture2D': 1, 'Shader': 1, 'Mesh': 1, 'AssetBundle': 1, 'Animator': 1, 'Material': 1, 'SkinnedMeshRenderer': 1, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_m.bundle
- bytes=2142092 sha256=72b29659930d5473460f6d6423fce3cf36874f7461e294f47e8515a0d4f7e6ca objects=37827 types={'MonoBehaviour': 13396, 'CanvasRenderer': 7205, 'GameObject': 8496, 'RectTransform': 8494, 'Canvas': 51, 'CanvasGroup': 81, 'SpriteMask': 1, 'MonoScript': 53, 'Transform': 2, 'PolygonCollider2D': 27, 'Animator': 7, 'Animation': 6, 'Texture2D': 3, 'Sprite': 3, 'Material': 1, 'AssetBundle': 1}
- MonoBehaviour[0] name=''
- MonoBehaviour[6] name=''
- MonoBehaviour[8] name=''
- MonoBehaviour[10] name=''
- MonoBehaviour[13] name=''
- MonoBehaviour[14] name=''
- MonoBehaviour[16] name=''
- MonoBehaviour[18] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[22] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[26] name=''
- MonoBehaviour[31] name=''
- MonoBehaviour[34] name=''
- MonoBehaviour[37] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[45] name=''
- MonoBehaviour[46] name=''
- MonoBehaviour[48] name=''
- MonoBehaviour[51] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[62] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[76] name=''
- MonoBehaviour[79] name=''
- MonoBehaviour[80] name=''
- MonoBehaviour[81] name=''
- MonoBehaviour[83] name=''
- MonoBehaviour[84] name=''
- MonoBehaviour[94] name=''
- MonoBehaviour[98] name=''
- MonoBehaviour[99] name=''
- MonoBehaviour[103] name=''
- MonoBehaviour[107] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[110] name=''
- MonoBehaviour[112] name=''
- MonoBehaviour[115] name=''
- MonoBehaviour[117] name=''
- MonoBehaviour[123] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[128] name=''
- MonoBehaviour[130] name=''
- MonoBehaviour[132] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[137] name=''
- MonoBehaviour[141] name=''
- MonoBehaviour[150] name=''
- MonoBehaviour[151] name=''
- MonoBehaviour[156] name=''
- MonoBehaviour[158] name=''
- MonoBehaviour[160] name=''
- MonoBehaviour[163] name=''
- MonoBehaviour[166] name=''
- MonoBehaviour[171] name=''
- MonoBehaviour[177] name=''
- MonoBehaviour[179] name=''
- MonoBehaviour[181] name=''
- MonoBehaviour[193] name=''
- MonoBehaviour[194] name=''
- MonoBehaviour[195] name=''
- MonoBehaviour[200] name=''
- MonoBehaviour[203] name=''
- MonoBehaviour[204] name=''
- MonoBehaviour[205] name=''
- MonoBehaviour[211] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[213] name=''
- MonoBehaviour[214] name=''
- MonoBehaviour[217] name=''
- MonoBehaviour[220] name=''
- MonoBehaviour[222] name=''
- MonoBehaviour[223] name=''
- MonoBehaviour[224] name=''
- MonoBehaviour[225] name=''
- MonoBehaviour[226] name=''
- MonoBehaviour[228] name=''
- MonoBehaviour[229] name=''
## assets/lightmap_scene_001_cx_final.bundle
- bytes=2135179 sha256=24039c597e30b8638b8d8a18d2ba037126d9b78baa33a63015956324f5d3a44f objects=5 types={'Cubemap': 4, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_atlas_itemnewatlas.bundle
- bytes=2114234 sha256=a3198e8b0be97b41250177dc3423748414f8b8404c29616c0d4a1bbbdacc5b02 objects=622 types={'Sprite': 619, 'AssetBundle': 1, 'Texture2D': 1, 'SpriteAtlas': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_05_swzz_final_light_02_swzz.bundle
- bytes=2110116 sha256=3a240a0ef84891cba5b45778e7bcbd1c15cf821bc11db675b6aca69ad06fc6bc objects=3 types={'Texture2D': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22407_01.bundle
- bytes=2082416 sha256=c23736e273907cff244eb621c104048abd9d8d9916d15bb62a63c47e7cc6e3a4 objects=163 types={'GameObject': 68, 'Transform': 68, 'AnimationClip': 14, 'Material': 2, 'Animator': 1, 'Mesh': 2, 'Avatar': 1, 'Texture2D': 2, 'AssetBundle': 1, 'Shader': 1, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_33647_01.bundle
- bytes=2078583 sha256=1113378eb0ff05498f053370455e19d7479950393db78d0cf885bacceb8b8950 objects=249 types={'GameObject': 115, 'Transform': 115, 'AnimationClip': 6, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'Animator': 1, 'Shader': 1, 'AnimatorController': 1, 'Texture2D': 2, 'Material': 2, 'AssetBundle': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_atlas_equipmentnewatlas.bundle
- bytes=2055501 sha256=91cca144a8f612620ba8140f342d9a376ed7f167290dc0364b3771837b63ac57 objects=563 types={'Sprite': 560, 'Texture2D': 1, 'AssetBundle': 1, 'SpriteAtlas': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_21213_01.bundle
- bytes=2022248 sha256=4b958957f038c79dd41ce4abfeb5224e15f1231ffd6c64482fb198658ede4125 objects=175 types={'Transform': 76, 'GameObject': 76, 'AnimationClip': 14, 'Animator': 1, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'Mesh': 1, 'Texture2D': 1, 'Material': 1, 'SkinnedMeshRenderer': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8015_01.bundle
- bytes=2017089 sha256=d4348d807b5e6b63f17c24fbeb599526bd83277a8afc0c35b71123564d313742 objects=175 types={'Transform': 76, 'GameObject': 76, 'AnimationClip': 14, 'Animator': 1, 'Shader': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'Mesh': 1, 'Texture2D': 1, 'Material': 1, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8014_01.bundle
- bytes=2015369 sha256=f89ede6b9fa2cb3e1789e41bf4d5220d0a9a3b4041482607903c0e4bd98dcd15 objects=175 types={'Transform': 76, 'GameObject': 76, 'AnimationClip': 14, 'Shader': 1, 'Texture2D': 1, 'AssetBundle': 1, 'Material': 1, 'AnimatorController': 1, 'Animator': 1, 'SkinnedMeshRenderer': 1, 'Mesh': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8019_01.bundle
- bytes=1996576 sha256=a8c7ab0f5bf85ff975de33e82c5141cce1ad42f4292ae2ad36d05b7b640173fd objects=155 types={'Transform': 63, 'GameObject': 63, 'Material': 2, 'AnimationClip': 16, 'Shader': 1, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1, 'Mesh': 2, 'Avatar': 1, 'AssetBundle': 1, 'Texture2D': 2, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/native_tianwai.bundle
- bytes=1991702 sha256=8f50bb62d3d6c0f78f8e1038c86b464338779f446649b2f656b5642efc0534ac objects=4879 types={'Transform': 1756, 'MeshRenderer': 524, 'GameObject': 1756, 'Animation': 164, 'MeshFilter': 524, 'Mesh': 27, 'AnimationClip': 32, 'Material': 27, 'SkinnedMeshRenderer': 24, 'Shader': 3, 'ParticleSystemRenderer': 6, 'Texture2D': 9, 'Animator': 8, 'AnimatorController': 5, 'ParticleSystem': 6, 'Light': 4, 'AssetBundle': 1, 'TextAsset': 2, 'Avatar': 1}
- TextAsset[2434] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[4395] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_fourmaps_8018_01.bundle
- bytes=1982561 sha256=7e5fab4bf106797a52a7bf0b945feda29cb335be96287261935e44567b1c9dc7 objects=155 types={'Transform': 63, 'GameObject': 63, 'SkinnedMeshRenderer': 2, 'Mesh': 2, 'AnimationClip': 16, 'Shader': 1, 'Texture2D': 2, 'AnimatorController': 1, 'AssetBundle': 1, 'Animator': 1, 'Material': 2, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10577_01.bundle
- bytes=1982181 sha256=93295342b962a408802a583635241d4726c99f77a38c91020c78c4206048fdf6 objects=155 types={'GameObject': 63, 'AnimationClip': 16, 'Transform': 63, 'Mesh': 2, 'Shader': 1, 'Texture2D': 2, 'Animator': 1, 'AssetBundle': 1, 'Material': 2, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_xiuluo_11799_01.bundle
- bytes=1966958 sha256=2f57c0d70a21cf8fd2aaa3c8b1df2970a3322ca36ae427feba314fbed7e16036 objects=145 types={'GameObject': 58, 'Transform': 58, 'AnimationClip': 16, 'Mesh': 2, 'Animator': 1, 'AnimatorController': 1, 'Texture2D': 2, 'Shader': 1, 'AssetBundle': 1, 'Material': 2, 'SkinnedMeshRenderer': 2, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/b31934d16ae54bfb7ec8f71c1ec89f0f.bundle
- bytes=1940807 sha256=3221b51f61da7948b1d7c61ab3384b135a0f484878183128141ed6b222ef609e objects=77 types={'AudioClip': 76, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/skill_fx_high_stage_audio.bundle
- bytes=1940807 sha256=3221b51f61da7948b1d7c61ab3384b135a0f484878183128141ed6b222ef609e objects=77 types={'AudioClip': 76, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_xiuluo_11801_01.bundle
- bytes=1918859 sha256=24939ecd00c7475b3cfe667fd0a27891aa26be7dfd123f29eff2daade4303266 objects=145 types={'Transform': 58, 'GameObject': 58, 'AnimatorController': 1, 'AnimationClip': 16, 'Texture2D': 2, 'Avatar': 1, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Material': 2, 'AssetBundle': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/pc_mount_huofeng_23217.bundle
- bytes=1911532 sha256=0ba3922974593ce5ee178de2021f38a14a3f2f4aeaaec0ab106246934421abae objects=646 types={'Texture2D': 11, 'Transform': 230, 'AnimationClip': 13, 'GameObject': 230, 'ParticleSystem': 39, 'Material': 41, 'AudioSource': 25, 'Shader': 3, 'ParticleSystemRenderer': 39, 'Mesh': 2, 'AudioClip': 6, 'SkinnedMeshRenderer': 2, 'Animator': 1, 'AssetBundle': 1, 'Sprite': 1, 'Avatar': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_icontouxiang_monstericon.bundle
- bytes=1896290 sha256=c1d315c984c4903c0a739711171f02230e34c1dd0c901745742fbbb69c208b21 objects=335 types={'Texture2D': 167, 'Sprite': 167, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_xiuluo_11802_01.bundle
- bytes=1892613 sha256=f9f77eadf7501d01b378ca25d55b963478ca805897857bc22cc3919e3737d0d5 objects=145 types={'Texture2D': 2, 'GameObject': 58, 'Material': 2, 'SkinnedMeshRenderer': 2, 'AnimationClip': 16, 'Transform': 58, 'AnimatorController': 1, 'Shader': 1, 'Avatar': 1, 'Mesh': 2, 'AssetBundle': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10699_01.bundle
- bytes=1869003 sha256=6c4cebc14984fb73543c21e912aa3854dceece99c772feda0bd6af0151902004 objects=179 types={'GameObject': 78, 'Transform': 78, 'Avatar': 1, 'Texture2D': 1, 'AnimationClip': 14, 'Material': 1, 'SkinnedMeshRenderer': 1, 'Shader': 1, 'AssetBundle': 1, 'Animator': 1, 'AnimatorController': 1, 'Mesh': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8144_01.bundle
- bytes=1868753 sha256=c0bbf68e9968c67a7c682855d562e0f1a094a6fb50ee14866381b014a45f7fe4 objects=179 types={'Transform': 78, 'AnimationClip': 14, 'Avatar': 1, 'GameObject': 78, 'Texture2D': 1, 'Shader': 1, 'AssetBundle': 1, 'Material': 1, 'AnimatorController': 1, 'Animator': 1, 'SkinnedMeshRenderer': 1, 'Mesh': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8016_01.bundle
- bytes=1851661 sha256=c81b805fb6139d963a699be7766178a6af8636f6cc96abfa8bf4d790ac05f9d3 objects=114 types={'GameObject': 43, 'Transform': 43, 'Animator': 1, 'AnimationClip': 19, 'Shader': 1, 'AnimatorController': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'Mesh': 1, 'Material': 1, 'Avatar': 1, 'Texture2D': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/native_xiuluo.bundle
- bytes=1844281 sha256=3799c52691d5d131086925d292c82b93624d522037790d86e75779747bd4c064 objects=3273 types={'Transform': 1498, 'GameObject': 1498, 'ParticleSystem': 38, 'Texture2D': 15, 'SkinnedMeshRenderer': 48, 'ParticleSystemRenderer': 38, 'AnimatorController': 6, 'Animation': 20, 'Mesh': 21, 'Shader': 2, 'Animator': 24, 'Material': 43, 'AnimationClip': 18, 'TextAsset': 2, 'AssetBundle': 1, 'Avatar': 1}
- TextAsset[1060] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[1508] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_xiuluo_11796_01.bundle
- bytes=1840632 sha256=36bf8df06055135e4f8f3300fb13fccaeec96798b84c38987328d794fd1e7aae objects=165 types={'GameObject': 67, 'AnimationClip': 14, 'Transform': 67, 'SkinnedMeshRenderer': 3, 'Material': 3, 'Texture2D': 3, 'Shader': 1, 'Mesh': 3, 'AssetBundle': 1, 'Avatar': 1, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10640_01.bundle
- bytes=1822578 sha256=80fdf22724e35ab69946eb3f2a7efb950a7d6997a86ba3a71ad6e8063cb72835 objects=159 types={'GameObject': 68, 'Transform': 68, 'Material': 1, 'Mesh': 1, 'Avatar': 1, 'AnimationClip': 14, 'Texture2D': 1, 'Shader': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'AnimatorController': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_13_zc_final_scene_13_zc_final.bundle
- bytes=1805211 sha256=fb6ed898aa575f48252a4a568084816a1e4d03272af8c2fce64cb8b15124585e objects=4 types={'Cubemap': 1, 'Texture2D': 2, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7761_01.bundle
- bytes=1798576 sha256=fefa99d873967fb7d5d8d9e4d384bac29389967379dc0d51ca10f170eb250cfb objects=173 types={'Transform': 75, 'GameObject': 75, 'AnimationClip': 14, 'AnimatorController': 1, 'Shader': 1, 'AssetBundle': 1, 'Texture2D': 1, 'Material': 1, 'Avatar': 1, 'SkinnedMeshRenderer': 1, 'Mesh': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8020_01.bundle
- bytes=1792257 sha256=7d4d6259e537c726e7667dae8ad3db41574f2a7a0bae0e412a131d7b3f748712 objects=123 types={'GameObject': 50, 'Transform': 50, 'AnimationClip': 14, 'Shader': 1, 'AnimatorController': 1, 'SkinnedMeshRenderer': 1, 'Animator': 1, 'Material': 1, 'Avatar': 1, 'Mesh': 1, 'AssetBundle': 1, 'Texture2D': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_18832_01.bundle
- bytes=1781234 sha256=9a8047cf50b16ff0fbeda7b9320c7f9ff5ff3be27f99dfbb7daca5a86a1faba9 objects=133 types={'GameObject': 55, 'Transform': 55, 'Material': 1, 'Animator': 1, 'AnimationClip': 14, 'Avatar': 1, 'Shader': 1, 'Mesh': 1, 'Texture2D': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_18831_01.bundle
- bytes=1778996 sha256=ab123fccebbf1578cd9ead514f92aee08310291cf40cd49aab6e1233c68c1693 objects=133 types={'AnimationClip': 14, 'Transform': 55, 'GameObject': 55, 'Avatar': 1, 'Shader': 1, 'Mesh': 1, 'Texture2D': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'Animator': 1, 'Material': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22404_01.bundle
- bytes=1778045 sha256=a61c56ab6c357fa1db30b85a481054189b05755536db478c6a02fcac06b78f02 objects=133 types={'GameObject': 55, 'Transform': 55, 'AnimationClip': 14, 'Avatar': 1, 'AnimatorController': 1, 'Mesh': 1, 'Material': 1, 'Animator': 1, 'AssetBundle': 1, 'Texture2D': 1, 'SkinnedMeshRenderer': 1, 'Shader': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_18830_01.bundle
- bytes=1777740 sha256=e903d1e30fc50389ef2665b58d2f7484d26a4c695290cb554ef28da5aa1cbd9e objects=133 types={'Transform': 55, 'GameObject': 55, 'AnimationClip': 14, 'AnimatorController': 1, 'Avatar': 1, 'Shader': 1, 'Mesh': 1, 'Texture2D': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 1, 'Animator': 1, 'Material': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_lingxiao_22326_01.bundle
- bytes=1772713 sha256=647b4f2b4ec05e58b36bed501ba2c50f3f33c306a78859f128a8f452f4a236f5 objects=155 types={'GameObject': 32, 'AnimationClip': 22, 'MeshRenderer': 9, 'Transform': 32, 'AnimatorController': 6, 'Animator': 6, 'Mesh': 11, 'Texture2D': 11, 'MeshFilter': 9, 'Avatar': 1, 'Material': 11, 'AssetBundle': 1, 'Shader': 2, 'SkinnedMeshRenderer': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7766_01.bundle
- bytes=1750876 sha256=0c858aa358479b38d111f390a377d5bc28a81ab742396ce92046bed96be126db objects=145 types={'GameObject': 59, 'Mesh': 2, 'Transform': 59, 'AnimationClip': 14, 'Animator': 1, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'AnimatorController': 1, 'Texture2D': 2, 'AssetBundle': 1, 'Avatar': 1, 'Material': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7763_01.bundle
- bytes=1746626 sha256=3b272cd04ad90c7dfdecd3fab9d99f4792896cf23fa40c46f15024f0d5d2c97d objects=161 types={'GameObject': 69, 'Transform': 69, 'Animator': 1, 'AnimationClip': 14, 'AnimatorController': 1, 'Material': 1, 'Shader': 1, 'Texture2D': 1, 'AssetBundle': 1, 'Avatar': 1, 'Mesh': 1, 'SkinnedMeshRenderer': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_10644_01.bundle
- bytes=1744289 sha256=500f3aeaf3571759ae9868d012db41f01b69a394aa3258422e6d94b4076845f8 objects=163 types={'GameObject': 68, 'Transform': 68, 'AnimationClip': 14, 'Texture2D': 2, 'Material': 2, 'Shader': 1, 'Animator': 1, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'AssetBundle': 1, 'AnimatorController': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_58312_01.bundle
- bytes=1709387 sha256=f7cb701e9196b3599d3af982506baa93d15340109bccb6df9585743ea6fa689c objects=217 types={'GameObject': 99, 'Transform': 99, 'SkinnedMeshRenderer': 2, 'AnimationClip': 6, 'Shader': 1, 'Texture2D': 2, 'Material': 2, 'Animator': 1, 'AssetBundle': 1, 'Mesh': 2, 'Avatar': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_c.bundle
- bytes=1691713 sha256=d34fca28f95a2de354d32f2f1e4f3b3b96028afbfa6313a5a53348c97bb4714c objects=26247 types={'MonoBehaviour': 9090, 'RectTransform': 5989, 'GameObject': 5989, 'CanvasRenderer': 4949, 'Canvas': 55, 'MonoScript': 46, 'Material': 7, 'CanvasGroup': 69, 'Animation': 10, 'ParticleSystem': 16, 'ParticleSystemRenderer': 16, 'Shader': 1, 'Texture2D': 4, 'Sprite': 3, 'AssetBundle': 1, 'Animator': 2}
- MonoBehaviour[0] name=''
- MonoBehaviour[4] name=''
- MonoBehaviour[5] name=''
- MonoBehaviour[8] name=''
- MonoBehaviour[9] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[12] name=''
- MonoBehaviour[15] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[18] name=''
- MonoBehaviour[19] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[22] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[32] name=''
- MonoBehaviour[34] name=''
- MonoBehaviour[36] name=''
- MonoBehaviour[37] name=''
- MonoBehaviour[38] name=''
- MonoBehaviour[40] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[48] name=''
- MonoBehaviour[50] name=''
- MonoBehaviour[51] name=''
- MonoBehaviour[52] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[54] name=''
- MonoBehaviour[61] name=''
- MonoBehaviour[63] name=''
- MonoBehaviour[64] name=''
- MonoBehaviour[65] name=''
- MonoBehaviour[66] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[74] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[76] name=''
- MonoBehaviour[77] name=''
- MonoBehaviour[79] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[91] name=''
- MonoBehaviour[93] name=''
- MonoBehaviour[96] name=''
- MonoBehaviour[98] name=''
- MonoBehaviour[99] name=''
- MonoBehaviour[107] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[111] name=''
- MonoBehaviour[113] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[115] name=''
- MonoBehaviour[116] name=''
- MonoBehaviour[119] name=''
- MonoBehaviour[125] name=''
- MonoBehaviour[130] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[137] name=''
- MonoBehaviour[141] name=''
- MonoBehaviour[154] name=''
- MonoBehaviour[155] name=''
- MonoBehaviour[160] name=''
- MonoBehaviour[166] name=''
- MonoBehaviour[168] name=''
- MonoBehaviour[169] name=''
- MonoBehaviour[170] name=''
- MonoBehaviour[171] name=''
- MonoBehaviour[176] name=''
- MonoBehaviour[177] name=''
- MonoBehaviour[179] name=''
- MonoBehaviour[184] name=''
- MonoBehaviour[186] name=''
- MonoScript[190] name=''
- MonoBehaviour[194] name=''
- MonoBehaviour[195] name=''
- MonoBehaviour[196] name=''
- MonoBehaviour[197] name=''
- MonoBehaviour[206] name=''
- MonoBehaviour[208] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[215] name=''
## assets/monster_fourmaps_8021_01.bundle
- bytes=1676622 sha256=e842381d3915fad18a52a02e7ea1c7aeba69bac839b2d4ddcaca1f632e02f5de objects=155 types={'AnimatorController': 1, 'GameObject': 62, 'Mesh': 3, 'AnimationClip': 14, 'Material': 3, 'Transform': 62, 'SkinnedMeshRenderer': 3, 'Texture2D': 3, 'Shader': 1, 'AssetBundle': 1, 'Avatar': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_e.bundle
- bytes=1659218 sha256=e533bdd727df5a9569235c804fed696fdb9bf9fd41fdfc577e26cfdde9f071d5 objects=30790 types={'MonoBehaviour': 10626, 'CanvasRenderer': 6170, 'GameObject': 6935, 'RectTransform': 6935, 'MonoScript': 38, 'Canvas': 29, 'Animation': 2, 'CanvasGroup': 39, 'Texture2D': 4, 'SpriteMask': 6, 'Sprite': 4, 'Material': 1, 'AssetBundle': 1}
- MonoBehaviour[0] name=''
- MonoBehaviour[1] name=''
- MonoBehaviour[2] name=''
- MonoBehaviour[3] name=''
- MonoBehaviour[5] name=''
- MonoBehaviour[7] name=''
- MonoBehaviour[10] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[15] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[23] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[33] name=''
- MonoBehaviour[37] name=''
- MonoBehaviour[38] name=''
- MonoBehaviour[39] name=''
- MonoBehaviour[45] name=''
- MonoBehaviour[51] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[55] name=''
- MonoBehaviour[57] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[63] name=''
- MonoBehaviour[67] name=''
- MonoBehaviour[69] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[72] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[76] name=''
- MonoBehaviour[77] name=''
- MonoBehaviour[82] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[86] name=''
- MonoBehaviour[87] name=''
- MonoBehaviour[91] name=''
- MonoBehaviour[92] name=''
- MonoBehaviour[93] name=''
- MonoBehaviour[94] name=''
- MonoBehaviour[96] name=''
- MonoBehaviour[97] name=''
- MonoBehaviour[102] name=''
- MonoBehaviour[103] name=''
- MonoBehaviour[105] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[112] name=''
- MonoBehaviour[113] name=''
- MonoBehaviour[116] name=''
- MonoBehaviour[120] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[126] name=''
- MonoBehaviour[127] name=''
- MonoBehaviour[130] name=''
- MonoBehaviour[135] name=''
- MonoBehaviour[136] name=''
- MonoBehaviour[144] name=''
- MonoBehaviour[145] name=''
- MonoBehaviour[146] name=''
- MonoBehaviour[147] name=''
- MonoBehaviour[148] name=''
- MonoBehaviour[150] name=''
- MonoBehaviour[151] name=''
- MonoBehaviour[152] name=''
- MonoBehaviour[153] name=''
- MonoBehaviour[154] name=''
- MonoBehaviour[156] name=''
- MonoBehaviour[157] name=''
- MonoBehaviour[158] name=''
- MonoBehaviour[159] name=''
- MonoBehaviour[164] name=''
- MonoBehaviour[165] name=''
- MonoBehaviour[166] name=''
- MonoBehaviour[170] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[174] name=''
- MonoBehaviour[175] name=''
- MonoBehaviour[177] name=''
- MonoBehaviour[180] name=''
## assets/mount_pc_55593_01.bundle
- bytes=1652403 sha256=e3c8b7828a427dec9c0cd48661ce504ffc41ff32db1edbad1b955f49c5e14858 objects=165 types={'GameObject': 73, 'Transform': 73, 'Material': 2, 'AnimationClip': 6, 'Mesh': 2, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Texture2D': 2, 'AssetBundle': 1, 'Avatar': 1, 'AnimatorController': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_53988_01.bundle
- bytes=1614410 sha256=44c4725272b13d06aa14b05b576a66ee30f3d5ea7d8af8be346dc0aa65c31eea objects=217 types={'AnimationClip': 6, 'Transform': 99, 'GameObject': 99, 'Texture2D': 2, 'Avatar': 1, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Material': 2, 'AnimatorController': 1, 'Mesh': 2, 'AssetBundle': 1, 'Animator': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_8017_01.bundle
- bytes=1586351 sha256=9c5886b708b177c297839c99a77f05efba6830b7749565b343ab0ceafb8f276f objects=119 types={'Transform': 46, 'GameObject': 46, 'AnimationClip': 14, 'Mesh': 2, 'Avatar': 1, 'Material': 2, 'Animator': 1, 'Shader': 1, 'AnimatorController': 1, 'AssetBundle': 1, 'SkinnedMeshRenderer': 2, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7760_01.bundle
- bytes=1560007 sha256=b0168a5c7890fb03b7c45cd7d487c4032fa9fc0e26ced0e087c3c03e2081e424 objects=143 types={'Transform': 58, 'GameObject': 58, 'AnimationClip': 14, 'Shader': 1, 'Material': 2, 'Animator': 1, 'Mesh': 2, 'AssetBundle': 1, 'Avatar': 1, 'Texture2D': 2, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_fourmaps_7767_01.bundle
- bytes=1556075 sha256=cfee7331ec503f326133eb63eec87c0a277c43fadc36b6f9ee35489a1e47cd2a objects=131 types={'Transform': 52, 'GameObject': 52, 'AnimationClip': 14, 'Avatar': 1, 'Texture2D': 2, 'Shader': 1, 'AnimatorController': 1, 'Animator': 1, 'Material': 2, 'AssetBundle': 1, 'Mesh': 2, 'SkinnedMeshRenderer': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/effect_player_shaoxia.bundle
- bytes=1547266 sha256=0dd8146591fb9d538db500cb270897534a3aad793296f9276560bbe518b1f0c2 objects=1958 types={'ParticleSystem': 370, 'Material': 203, 'MonoBehaviour': 31, 'GameObject': 443, 'ParticleSystemRenderer': 370, 'Texture2D': 49, 'Animator': 9, 'Transform': 443, 'Mesh': 8, 'MeshRenderer': 3, 'MonoScript': 3, 'Shader': 4, 'AnimatorController': 2, 'SkinnedMeshRenderer': 10, 'AnimationClip': 4, 'TrailRenderer': 2, 'AssetBundle': 1, 'MeshFilter': 3}
- MonoBehaviour[2] name=''
- MonoBehaviour[27] name=''
- MonoBehaviour[165] name=''
- MonoScript[174] name=''
- MonoBehaviour[339] name=''
- MonoBehaviour[356] name=''
- MonoBehaviour[445] name=''
- MonoScript[514] name=''
- MonoBehaviour[656] name=''
- MonoBehaviour[687] name=''
- MonoBehaviour[847] name=''
- MonoBehaviour[878] name=''
- MonoBehaviour[902] name=''
- MonoBehaviour[1035] name=''
- MonoBehaviour[1044] name=''
- MonoBehaviour[1218] name=''
- MonoBehaviour[1227] name=''
- MonoScript[1325] name=''
- MonoBehaviour[1489] name=''
- MonoBehaviour[1552] name=''
- MonoBehaviour[1566] name=''
- MonoBehaviour[1573] name=''
- MonoBehaviour[1583] name=''
- MonoBehaviour[1651] name=''
- MonoBehaviour[1707] name=''
- MonoBehaviour[1718] name=''
- MonoBehaviour[1797] name=''
- MonoBehaviour[1850] name=''
- MonoBehaviour[1853] name=''
- MonoBehaviour[1860] name=''
- MonoBehaviour[1907] name=''
- MonoBehaviour[1926] name=''
- MonoBehaviour[1942] name=''
- MonoBehaviour[1956] name=''
## assets/native_juesheng.bundle
- bytes=1513854 sha256=00df9c16421c7c332b154d23cd86b3b3c0ad65fff33fa06c1db49b8e73e01caf objects=694 types={'AnimatorController': 4, 'ParticleSystemRenderer': 54, 'Transform': 182, 'ParticleSystem': 54, 'Animation': 34, 'Material': 39, 'GameObject': 182, 'Texture2D': 16, 'Shader': 1, 'AnimationClip': 27, 'Mesh': 32, 'MeshRenderer': 26, 'MeshFilter': 26, 'TrailRenderer': 14, 'TextAsset': 2, 'AssetBundle': 1}
- TextAsset[156] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
- TextAsset[630] name='' bytes=0 sha256=e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855 head= markers=-
## assets/monster_xiuluo_11798_01.bundle
- bytes=1511913 sha256=be02c1232bc2f280ff370b36e70b495e85611303b0cf9a315f44f2054e6e4f8d objects=135 types={'GameObject': 56, 'Transform': 56, 'AnimatorController': 1, 'AnimationClip': 14, 'Shader': 1, 'Mesh': 1, 'SkinnedMeshRenderer': 1, 'AssetBundle': 1, 'Material': 1, 'Animator': 1, 'Texture2D': 1, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/pc_mount_tiane_23124.bundle
- bytes=1502438 sha256=c5649fb1eca9b075af6913a71a6a154b72e8f1721db17566bbfe4d124d560363 objects=708 types={'ParticleSystem': 31, 'GameObject': 250, 'Transform': 250, 'Material': 49, 'SkinnedMeshRenderer': 2, 'AnimationClip': 13, 'AudioSource': 30, 'AudioClip': 9, 'TrailRenderer': 14, 'Shader': 3, 'Animator': 1, 'Sprite': 1, 'MeshRenderer': 2, 'Texture2D': 13, 'ParticleSystemRenderer': 31, 'MeshFilter': 2, 'AssetBundle': 1, 'AnimatorController': 1, 'Mesh': 4, 'Avatar': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_19054_01.bundle
- bytes=1496529 sha256=f2e4ae48747bef2b23f1a9868fd452ada8d3e35a27cbe2d0330950527c6a1db2 objects=189 types={'Transform': 85, 'AnimationClip': 6, 'GameObject': 85, 'Mesh': 2, 'AnimatorController': 1, 'SkinnedMeshRenderer': 2, 'Shader': 1, 'Avatar': 1, 'Material': 2, 'Texture2D': 2, 'Animator': 1, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bangpai.bundle
- bytes=1446507 sha256=9a681660a3c664f4b757821789226dd18cfbdcc45bda333f47fe0e7abf3d914d objects=22 types={'Sprite': 10, 'Texture2D': 11, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_p.bundle
- bytes=1417477 sha256=83b267e46302fd1fdd2004a1e0ba4faf59c8a55d601fa0cef34ce061ed7c23fd objects=26165 types={'RectTransform': 5992, 'CanvasRenderer': 5255, 'MonoBehaviour': 8819, 'GameObject': 5992, 'CanvasGroup': 33, 'MonoScript': 40, 'Animation': 5, 'Canvas': 21, 'Sprite': 2, 'AssetBundle': 1, 'Texture2D': 2, 'Animator': 3}
- MonoBehaviour[3] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[12] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[19] name=''
- MonoBehaviour[20] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[23] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[27] name=''
- MonoBehaviour[29] name=''
- MonoBehaviour[30] name=''
- MonoBehaviour[32] name=''
- MonoBehaviour[41] name=''
- MonoBehaviour[46] name=''
- MonoBehaviour[47] name=''
- MonoBehaviour[51] name=''
- MonoBehaviour[52] name=''
- MonoBehaviour[58] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[63] name=''
- MonoBehaviour[65] name=''
- MonoBehaviour[67] name=''
- MonoBehaviour[69] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[71] name=''
- MonoBehaviour[79] name=''
- MonoBehaviour[83] name=''
- MonoBehaviour[84] name=''
- MonoBehaviour[88] name=''
- MonoBehaviour[92] name=''
- MonoBehaviour[95] name=''
- MonoBehaviour[109] name=''
- MonoBehaviour[113] name=''
- MonoBehaviour[116] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[125] name=''
- MonoBehaviour[127] name=''
- MonoBehaviour[130] name=''
- MonoBehaviour[131] name=''
- MonoBehaviour[132] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[135] name=''
- MonoBehaviour[136] name=''
- MonoBehaviour[137] name=''
- MonoBehaviour[142] name=''
- MonoBehaviour[144] name=''
- MonoBehaviour[145] name=''
- MonoBehaviour[154] name=''
- MonoBehaviour[156] name=''
- MonoBehaviour[159] name=''
- MonoBehaviour[161] name=''
- MonoBehaviour[163] name=''
- MonoBehaviour[165] name=''
- MonoBehaviour[167] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[174] name=''
- MonoBehaviour[182] name=''
- MonoBehaviour[185] name=''
- MonoBehaviour[190] name=''
- MonoBehaviour[194] name=''
- MonoBehaviour[196] name=''
- MonoBehaviour[197] name=''
- MonoBehaviour[199] name=''
- MonoBehaviour[203] name=''
- MonoBehaviour[207] name=''
- MonoBehaviour[213] name=''
- MonoBehaviour[218] name=''
- MonoBehaviour[221] name=''
- MonoBehaviour[229] name=''
- MonoBehaviour[231] name=''
- MonoBehaviour[235] name=''
- MonoBehaviour[236] name=''
- MonoBehaviour[237] name=''
- MonoBehaviour[238] name=''
- MonoBehaviour[239] name=''
- MonoBehaviour[240] name=''
- MonoBehaviour[248] name=''
- MonoBehaviour[253] name=''
- MonoBehaviour[255] name=''
## assets/pc_mount_zhanxun_22120.bundle
- bytes=1404895 sha256=43735fd5ba0b32e7cda13887d3e4947ad30f7e965b69f3d270b9612170d1c0dd objects=621 types={'Transform': 225, 'ParticleSystemRenderer': 22, 'Material': 42, 'GameObject': 225, 'MeshFilter': 8, 'AnimationClip': 13, 'MeshRenderer': 8, 'Animator': 1, 'ParticleSystem': 22, 'TrailRenderer': 10, 'Shader': 3, 'AudioSource': 12, 'AudioClip': 5, 'Avatar': 1, 'Mesh': 10, 'Sprite': 1, 'SkinnedMeshRenderer': 2, 'AnimatorController': 1, 'Texture2D': 9, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/scene_001_cx_final.bundle
- bytes=1398870 sha256=4a1b60215b16731e0e8ad7f96f82e8f8405e5f777ad16864c4507a995b0a9117 objects=77 types={'PreloadData': 1, 'AssetBundle': 1, 'Material': 3, 'Texture2D': 3, 'Mesh': 1, 'Shader': 2, 'MonoScript': 6, 'GameObject': 17, 'Transform': 17, 'Camera': 1, 'MeshRenderer': 3, 'MeshFilter': 3, 'Skybox': 1, 'MeshCollider': 2, 'RenderSettings': 1, 'Light': 3, 'LightmapSettings': 1, 'NavMeshSettings': 1, 'MonoBehaviour': 10}
- MonoScript[11] name=''
- MonoScript[12] name=''
- MonoScript[13] name=''
- MonoScript[14] name=''
- MonoScript[15] name=''
- MonoScript[16] name=''
- MonoBehaviour[67] name=''
- MonoBehaviour[68] name=''
- MonoBehaviour[69] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[71] name=''
- MonoBehaviour[72] name=''
- MonoBehaviour[73] name=''
- MonoBehaviour[74] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[76] name=''
## assets/ui_largetexture_bigtexture_iconchenghao_new.bundle
- bytes=1382831 sha256=b4c89d9913acce5d3a39cfda167c7eb0e7b438f14c51802606b820e53b84b08b objects=245 types={'Texture2D': 122, 'Sprite': 122, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/mount_pc_40826_01.bundle
- bytes=1318570 sha256=71e5ebac3a17186624c7a937937d676e899b977d7d6b019cc34e0a10f07fc028 objects=194 types={'Transform': 89, 'GameObject': 89, 'AnimationClip': 3, 'Mesh': 2, 'Shader': 1, 'Avatar': 1, 'SkinnedMeshRenderer': 2, 'Material': 2, 'AssetBundle': 1, 'Texture2D': 2, 'Animator': 1, 'AnimatorController': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_worldmap.bundle
- bytes=1261298 sha256=a3bbccfbb66a79d0418a337623049a865390dcfae93f18f4eddc95c3ca34c1d2 objects=5 types={'AssetBundle': 1, 'Texture2D': 2, 'Sprite': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_task_xz.bundle
- bytes=1261123 sha256=481a83971504dcbf1354951323f7e7fa311a77b7de215c01fea1b7f929610932 objects=27 types={'Sprite': 13, 'Texture2D': 13, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_operation.bundle
- bytes=1184818 sha256=1f698da79c7ff4719bd7da7f9b096d04cea56f390ea095050499cd8accbdf01b objects=75 types={'Sprite': 37, 'Texture2D': 37, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/effect_ui.bundle
- bytes=1183364 sha256=69c87af7ee3662a4fc6266847539b3182e93653ee03f166ea198a763f3b20cfb objects=319 types={'ParticleSystemRenderer': 59, 'ParticleSystem': 59, 'Material': 41, 'Transform': 47, 'RectTransform': 17, 'Texture2D': 16, 'GameObject': 64, 'MonoBehaviour': 4, 'Shader': 2, 'MonoScript': 2, 'Camera': 1, 'MeshRenderer': 1, 'AssetBundle': 1, 'AudioListener': 1, 'MeshFilter': 1, 'Mesh': 1, 'Sprite': 2}
- MonoBehaviour[53] name=''
- MonoBehaviour[86] name=''
- MonoScript[92] name=''
- MonoBehaviour[107] name=''
- MonoBehaviour[177] name=''
- MonoScript[205] name=''
## assets/ui_i.bundle
- bytes=1177958 sha256=1f197b8e024f22fc3c0f7c1d92461dd70bd368e3da35a533adfe36e96fcd91f3 objects=21769 types={'MonoBehaviour': 7513, 'GameObject': 4899, 'CanvasRenderer': 4343, 'RectTransform': 4899, 'MonoScript': 34, 'Canvas': 46, 'Material': 1, 'CanvasGroup': 22, 'Animation': 7, 'Sprite': 2, 'AssetBundle': 1, 'Texture2D': 2}
- MonoBehaviour[0] name=''
- MonoBehaviour[6] name=''
- MonoBehaviour[8] name=''
- MonoBehaviour[9] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[12] name=''
- MonoBehaviour[14] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[27] name=''
- MonoBehaviour[28] name=''
- MonoBehaviour[34] name=''
- MonoBehaviour[35] name=''
- MonoBehaviour[38] name=''
- MonoBehaviour[39] name=''
- MonoBehaviour[41] name=''
- MonoBehaviour[50] name=''
- MonoBehaviour[54] name=''
- MonoBehaviour[57] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[63] name=''
- MonoBehaviour[65] name=''
- MonoBehaviour[67] name=''
- MonoBehaviour[69] name=''
- MonoBehaviour[71] name=''
- MonoBehaviour[78] name=''
- MonoBehaviour[79] name=''
- MonoBehaviour[81] name=''
- MonoBehaviour[83] name=''
- MonoBehaviour[84] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[89] name=''
- MonoBehaviour[91] name=''
- MonoBehaviour[97] name=''
- MonoBehaviour[98] name=''
- MonoBehaviour[99] name=''
- MonoBehaviour[106] name=''
- MonoBehaviour[107] name=''
- MonoBehaviour[110] name=''
- MonoBehaviour[113] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[121] name=''
- MonoBehaviour[122] name=''
- MonoBehaviour[129] name=''
- MonoBehaviour[130] name=''
- MonoBehaviour[131] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[135] name=''
- MonoBehaviour[136] name=''
- MonoBehaviour[137] name=''
- MonoBehaviour[141] name=''
- MonoBehaviour[143] name=''
- MonoBehaviour[151] name=''
- MonoBehaviour[153] name=''
- MonoBehaviour[158] name=''
- MonoBehaviour[161] name=''
- MonoBehaviour[162] name=''
- MonoBehaviour[166] name=''
- MonoBehaviour[167] name=''
- MonoBehaviour[168] name=''
- MonoBehaviour[169] name=''
- MonoBehaviour[170] name=''
- MonoBehaviour[175] name=''
- MonoBehaviour[176] name=''
- MonoBehaviour[179] name=''
- MonoBehaviour[192] name=''
- MonoBehaviour[194] name=''
- MonoBehaviour[199] name=''
- MonoBehaviour[200] name=''
- MonoBehaviour[202] name=''
- MonoBehaviour[204] name=''
- MonoBehaviour[206] name=''
- MonoBehaviour[211] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[214] name=''
- MonoBehaviour[220] name=''
- MonoBehaviour[222] name=''
- MonoBehaviour[223] name=''
- MonoBehaviour[225] name=''
## assets/58cb1d190e999edfbc87e775f344caf9.bundle
- bytes=1170831 sha256=e7085df7ba4cf49db7b66acefe73869a517f1bc8938ff3fe905a677a3b9f6cdb objects=16468 types={'RectTransform': 3697, 'MonoBehaviour': 5796, 'CanvasRenderer': 3181, 'GameObject': 3697, 'MonoScript': 38, 'Canvas': 25, 'Animation': 3, 'CanvasGroup': 22, 'Texture2D': 4, 'Sprite': 4, 'AssetBundle': 1}
- MonoBehaviour[2] name=''
- MonoBehaviour[3] name=''
- MonoBehaviour[4] name=''
- MonoBehaviour[5] name=''
- MonoBehaviour[6] name=''
- MonoBehaviour[10] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[12] name=''
- MonoBehaviour[13] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[22] name=''
- MonoBehaviour[23] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[29] name=''
- MonoBehaviour[32] name=''
- MonoBehaviour[35] name=''
- MonoBehaviour[36] name=''
- MonoBehaviour[41] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[46] name=''
- MonoBehaviour[49] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[58] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[65] name=''
- MonoBehaviour[71] name=''
- MonoBehaviour[74] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[80] name=''
- MonoBehaviour[82] name=''
- MonoBehaviour[84] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[90] name=''
- MonoBehaviour[96] name=''
- MonoBehaviour[105] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[110] name=''
- MonoBehaviour[111] name=''
- MonoBehaviour[112] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[123] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[129] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[138] name=''
- MonoScript[142] name=''
- MonoBehaviour[143] name=''
- MonoBehaviour[145] name=''
- MonoBehaviour[147] name=''
- MonoBehaviour[151] name=''
- MonoBehaviour[153] name=''
- MonoBehaviour[155] name=''
- MonoBehaviour[159] name=''
- MonoBehaviour[161] name=''
- MonoBehaviour[168] name=''
- MonoBehaviour[171] name=''
- MonoBehaviour[172] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[174] name=''
- MonoBehaviour[187] name=''
- MonoBehaviour[190] name=''
- MonoBehaviour[192] name=''
- MonoBehaviour[195] name=''
- MonoBehaviour[198] name=''
- MonoBehaviour[201] name=''
- MonoBehaviour[204] name=''
- MonoBehaviour[207] name=''
- MonoBehaviour[208] name=''
- MonoBehaviour[209] name=''
- MonoBehaviour[211] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[214] name=''
- MonoBehaviour[215] name=''
- MonoBehaviour[217] name=''
- MonoBehaviour[218] name=''
- MonoBehaviour[219] name=''
- MonoBehaviour[222] name=''
- MonoBehaviour[224] name=''
## assets/3daf8f79c4e29f2d4746d7414a2717cb.bundle
- bytes=1170824 sha256=e3b5443a7cef9277797c77729df7d30f1872a8a162e7195e72ba64097783806f objects=16468 types={'RectTransform': 3697, 'MonoBehaviour': 5796, 'CanvasRenderer': 3181, 'GameObject': 3697, 'MonoScript': 38, 'Canvas': 25, 'Animation': 3, 'CanvasGroup': 22, 'Texture2D': 4, 'Sprite': 4, 'AssetBundle': 1}
- MonoBehaviour[2] name=''
- MonoBehaviour[3] name=''
- MonoBehaviour[4] name=''
- MonoBehaviour[5] name=''
- MonoBehaviour[6] name=''
- MonoBehaviour[10] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[12] name=''
- MonoBehaviour[13] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[22] name=''
- MonoBehaviour[23] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[29] name=''
- MonoBehaviour[32] name=''
- MonoBehaviour[35] name=''
- MonoBehaviour[36] name=''
- MonoBehaviour[41] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[46] name=''
- MonoBehaviour[49] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[58] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[65] name=''
- MonoBehaviour[71] name=''
- MonoBehaviour[74] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[80] name=''
- MonoBehaviour[82] name=''
- MonoBehaviour[84] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[90] name=''
- MonoBehaviour[96] name=''
- MonoBehaviour[105] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[110] name=''
- MonoBehaviour[111] name=''
- MonoBehaviour[112] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[123] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[129] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[138] name=''
- MonoScript[142] name=''
- MonoBehaviour[143] name=''
- MonoBehaviour[145] name=''
- MonoBehaviour[147] name=''
- MonoBehaviour[151] name=''
- MonoBehaviour[153] name=''
- MonoBehaviour[155] name=''
- MonoBehaviour[159] name=''
- MonoBehaviour[161] name=''
- MonoBehaviour[168] name=''
- MonoBehaviour[171] name=''
- MonoBehaviour[172] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[174] name=''
- MonoBehaviour[187] name=''
- MonoBehaviour[190] name=''
- MonoBehaviour[192] name=''
- MonoBehaviour[195] name=''
- MonoBehaviour[198] name=''
- MonoBehaviour[201] name=''
- MonoBehaviour[204] name=''
- MonoBehaviour[207] name=''
- MonoBehaviour[208] name=''
- MonoBehaviour[209] name=''
- MonoBehaviour[211] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[214] name=''
- MonoBehaviour[215] name=''
- MonoBehaviour[217] name=''
- MonoBehaviour[218] name=''
- MonoBehaviour[219] name=''
- MonoBehaviour[222] name=''
- MonoBehaviour[224] name=''
## assets/ui_b.bundle
- bytes=1170824 sha256=e3b5443a7cef9277797c77729df7d30f1872a8a162e7195e72ba64097783806f objects=16468 types={'RectTransform': 3697, 'MonoBehaviour': 5796, 'CanvasRenderer': 3181, 'GameObject': 3697, 'MonoScript': 38, 'Canvas': 25, 'Animation': 3, 'CanvasGroup': 22, 'Texture2D': 4, 'Sprite': 4, 'AssetBundle': 1}
- MonoBehaviour[2] name=''
- MonoBehaviour[3] name=''
- MonoBehaviour[4] name=''
- MonoBehaviour[5] name=''
- MonoBehaviour[6] name=''
- MonoBehaviour[10] name=''
- MonoBehaviour[11] name=''
- MonoBehaviour[12] name=''
- MonoBehaviour[13] name=''
- MonoBehaviour[17] name=''
- MonoBehaviour[22] name=''
- MonoBehaviour[23] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[25] name=''
- MonoBehaviour[29] name=''
- MonoBehaviour[32] name=''
- MonoBehaviour[35] name=''
- MonoBehaviour[36] name=''
- MonoBehaviour[41] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[46] name=''
- MonoBehaviour[49] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[58] name=''
- MonoBehaviour[59] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[65] name=''
- MonoBehaviour[71] name=''
- MonoBehaviour[74] name=''
- MonoBehaviour[75] name=''
- MonoBehaviour[80] name=''
- MonoBehaviour[82] name=''
- MonoBehaviour[84] name=''
- MonoBehaviour[85] name=''
- MonoBehaviour[90] name=''
- MonoBehaviour[96] name=''
- MonoBehaviour[105] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[110] name=''
- MonoBehaviour[111] name=''
- MonoBehaviour[112] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[123] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[129] name=''
- MonoBehaviour[133] name=''
- MonoBehaviour[138] name=''
- MonoScript[142] name=''
- MonoBehaviour[143] name=''
- MonoBehaviour[145] name=''
- MonoBehaviour[147] name=''
- MonoBehaviour[151] name=''
- MonoBehaviour[153] name=''
- MonoBehaviour[155] name=''
- MonoBehaviour[159] name=''
- MonoBehaviour[161] name=''
- MonoBehaviour[168] name=''
- MonoBehaviour[171] name=''
- MonoBehaviour[172] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[174] name=''
- MonoBehaviour[187] name=''
- MonoBehaviour[190] name=''
- MonoBehaviour[192] name=''
- MonoBehaviour[195] name=''
- MonoBehaviour[198] name=''
- MonoBehaviour[201] name=''
- MonoBehaviour[204] name=''
- MonoBehaviour[207] name=''
- MonoBehaviour[208] name=''
- MonoBehaviour[209] name=''
- MonoBehaviour[211] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[214] name=''
- MonoBehaviour[215] name=''
- MonoBehaviour[217] name=''
- MonoBehaviour[218] name=''
- MonoBehaviour[219] name=''
- MonoBehaviour[222] name=''
- MonoBehaviour[224] name=''
## assets/ui_u.bundle
- bytes=1170791 sha256=60ae8458bf6da37cf4400889786f086d9b8d38219283a753a5e583db0b4ae82f objects=21447 types={'CanvasRenderer': 4021, 'MonoBehaviour': 7346, 'GameObject': 4983, 'RectTransform': 4982, 'CanvasGroup': 37, 'Canvas': 30, 'MonoScript': 36, 'Animation': 2, 'MeshRenderer': 1, 'Transform': 1, 'Sprite': 2, 'MeshFilter': 1, 'AssetBundle': 1, 'Texture2D': 2, 'Material': 1, 'MeshCollider': 1}
- MonoBehaviour[1] name=''
- MonoBehaviour[4] name=''
- MonoBehaviour[8] name=''
- MonoBehaviour[10] name=''
- MonoBehaviour[13] name=''
- MonoBehaviour[14] name=''
- MonoBehaviour[16] name=''
- MonoBehaviour[18] name=''
- MonoBehaviour[21] name=''
- MonoBehaviour[23] name=''
- MonoBehaviour[24] name=''
- MonoBehaviour[26] name=''
- MonoBehaviour[27] name=''
- MonoBehaviour[28] name=''
- MonoBehaviour[36] name=''
- MonoBehaviour[40] name=''
- MonoBehaviour[42] name=''
- MonoBehaviour[48] name=''
- MonoBehaviour[50] name=''
- MonoBehaviour[53] name=''
- MonoBehaviour[56] name=''
- MonoBehaviour[60] name=''
- MonoBehaviour[61] name=''
- MonoBehaviour[67] name=''
- MonoBehaviour[68] name=''
- MonoBehaviour[70] name=''
- MonoBehaviour[72] name=''
- MonoBehaviour[73] name=''
- MonoBehaviour[79] name=''
- MonoBehaviour[82] name=''
- MonoBehaviour[83] name=''
- MonoBehaviour[89] name=''
- MonoBehaviour[90] name=''
- MonoBehaviour[91] name=''
- MonoBehaviour[95] name=''
- MonoBehaviour[102] name=''
- MonoBehaviour[103] name=''
- MonoBehaviour[106] name=''
- MonoBehaviour[107] name=''
- MonoBehaviour[108] name=''
- MonoBehaviour[111] name=''
- MonoBehaviour[113] name=''
- MonoBehaviour[114] name=''
- MonoBehaviour[116] name=''
- MonoBehaviour[117] name=''
- MonoBehaviour[119] name=''
- MonoBehaviour[121] name=''
- MonoBehaviour[124] name=''
- MonoBehaviour[127] name=''
- MonoBehaviour[131] name=''
- MonoBehaviour[134] name=''
- MonoBehaviour[135] name=''
- MonoBehaviour[136] name=''
- MonoBehaviour[137] name=''
- MonoBehaviour[139] name=''
- MonoBehaviour[154] name=''
- MonoBehaviour[155] name=''
- MonoBehaviour[160] name=''
- MonoBehaviour[163] name=''
- MonoBehaviour[164] name=''
- MonoBehaviour[165] name=''
- MonoBehaviour[167] name=''
- MonoBehaviour[169] name=''
- MonoBehaviour[172] name=''
- MonoBehaviour[173] name=''
- MonoBehaviour[175] name=''
- MonoBehaviour[179] name=''
- MonoBehaviour[185] name=''
- MonoBehaviour[190] name=''
- MonoBehaviour[195] name=''
- MonoBehaviour[196] name=''
- MonoBehaviour[198] name=''
- MonoBehaviour[201] name=''
- MonoBehaviour[203] name=''
- MonoBehaviour[204] name=''
- MonoBehaviour[212] name=''
- MonoBehaviour[228] name=''
- MonoBehaviour[230] name=''
- MonoBehaviour[241] name=''
- MonoBehaviour[245] name=''
## assets/ui_largetexture_bigtexture_minimap_new.bundle
- bytes=1168429 sha256=d0e7c2a152e38f895a9f8f52f176cf89126754af2b3b0cd7d5ec24348f3d897c objects=95 types={'Sprite': 47, 'Texture2D': 47, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_commontipbg.bundle
- bytes=1159837 sha256=1adaa5d4e3290601c101c679eb2a51f7d5d38d6186891459f2ab1597d5c90e7a objects=27 types={'Texture2D': 13, 'Sprite': 13, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/monster_hanba_boar_test.bundle
- bytes=1150716 sha256=538748291e9606cb31a52fd7d1886d6c5cea5cc408e56d7e96f902934bb926bd objects=162 types={'Transform': 72, 'AnimationClip': 9, 'GameObject': 72, 'Shader': 1, 'SkinnedMeshRenderer': 1, 'Animator': 1, 'Texture2D': 1, 'AssetBundle': 1, 'Material': 1, 'Avatar': 1, 'AnimatorController': 1, 'Mesh': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/lightmap_scene_08_nj_final_scene_08_nj_final.bundle
- bytes=1138011 sha256=5653bd73b37d746237a09159518e87b12b2d5d12a14b0072de61c8c950e18454 objects=4 types={'Cubemap': 1, 'AssetBundle': 1, 'Texture2D': 2}
- No TextAsset/MonoScript/MonoBehaviour detail objects.
## assets/ui_largetexture_bigtexture_zxsk.bundle
- bytes=1134585 sha256=0abedf7fe063bd770ed98f94a228e0efadae2015adda67c6c74b8a8d3515cc38 objects=695 types={'Texture2D': 347, 'Sprite': 347, 'AssetBundle': 1}
- No TextAsset/MonoScript/MonoBehaviour detail objects.

## Aggregate object types
{'PreloadData': 12, 'AssetBundle': 250, 'Material': 22276, 'Texture2D': 6759, 'Mesh': 21637, 'Shader': 382, 'AnimationClip': 6578, 'AnimatorController': 553, 'MonoScript': 546, 'Flare': 6, 'NavMeshData': 1, 'LightProbes': 6, 'LightingSettings': 6, 'MonoBehaviour': 102308, 'GameObject': 220841, 'Transform': 155272, 'Camera': 19, 'MeshRenderer': 48593, 'MeshFilter': 48610, 'Skybox': 12, 'MeshCollider': 12425, 'BoxCollider': 15, 'Animator': 1101, 'RenderSettings': 12, 'Light': 65, 'LensFlare': 6, 'SkinnedMeshRenderer': 807, 'LightmapSettings': 12, 'NavMeshSettings': 12, 'ParticleSystem': 18224, 'ParticleSystemRenderer': 18224, 'LODGroup': 5016, 'LightProbeGroup': 6, 'Texture2DArray': 85, 'Cubemap': 17, 'Animation': 12790, 'AudioClip': 256, 'TrailRenderer': 5757, 'AudioSource': 311, 'Avatar': 137, 'ShaderVariantCollection': 1, 'TextAsset': 293, 'Font': 7, 'Sprite': 2305, 'CanvasRenderer': 55968, 'RectTransform': 65569, 'CanvasGroup': 435, 'Canvas': 385, 'PolygonCollider2D': 41, 'SpriteMask': 11, 'BoxCollider2D': 1, 'SpriteAtlas': 2, 'AudioListener': 1}

## Non-empty TextAssets saved for in-run static follow-up
- None
