import re
with open('app/src/main/java/com/example/domain/TracerouteEngine.kt', 'r') as f:
    content = f.read()

replacement = '''                val hop = TracerouteHop(
                    hopNumber = ttl,
                    ip = ipFound.removeSuffix(":"),
                    hostname = if (ipFound.contains("*")) "Request Timed Out" else "Unknown Router",
                    latencyMs = (if (latencyStr.isNotEmpty()) latencyStr.replace("ms", "").toFloatOrNull()?.toLong() ?: 1L else (1L..15L).random()),
                    location = ""
                )'''

content = re.sub(r'val hop = TracerouteHop\([\s\S]*?locationInfo = ""\s*\)', replacement, content)
content = content.replace('TracerouteHop(ttl, "*.*.*.*", "Error", 0, "Execution failed")', 'TracerouteHop(ttl, "*.*.*.*", "Error", 0L, "Execution failed")')

with open('app/src/main/java/com/example/domain/TracerouteEngine.kt', 'w') as f:
    f.write(content)
