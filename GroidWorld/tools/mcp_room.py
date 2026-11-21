"""Look at a room through the minecraft-structure MCP server (WebitroHQ, ~/Developer/tools/minecraft-structure-mcp).

The server is registered in Claude Code, not OpenCode, so this script starts it over stdio and calls its tools
directly. Run it with the MCP server's own virtualenv (the `mcp` client lives there):

    ~/Developer/tools/minecraft-structure-mcp/.venv/bin/python tools/mcp_room.py info ROOM.nbt
    ~/Developer/tools/minecraft-structure-mcp/.venv/bin/python tools/mcp_room.py walk ROOM.nbt
    ~/Developer/tools/minecraft-structure-mcp/.venv/bin/python tools/mcp_room.py render ROOM.nbt --out DIR --cut 6
    ~/Developer/tools/minecraft-structure-mcp/.venv/bin/python tools/mcp_room.py layer ROOM.nbt --y 2 --out DIR

`render` writes one PNG per view (se, sw, nw, ne); `layer` writes the top-down plan. Paths may be relative to
GroidWorld/. MCSTRUCT_EXTRA_ASSETS is filled with the pack's own resources and every reference mod jar found in
the Groid Pack OG instance, so modded blocks render with their real models and textures.
"""
import argparse
import asyncio
import base64
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WIN = os.name == "nt"
if WIN:
    MCP = os.path.join(os.path.expanduser("~"), "Documents", "minecraft-structure-mcp")
    INSTANCE = os.path.join(os.path.expanduser("~"), "curseforge", "minecraft", "Instances", "Test modpack", "mods")
    CLIENT = os.path.join(os.path.expanduser("~"), "curseforge", "minecraft", "Install", "versions", "1.20.1", "1.20.1.jar")
    PYTHON = os.path.join(MCP, ".venv", "Scripts", "python.exe")
else:
    MCP = os.path.expanduser("~/Developer/tools/minecraft-structure-mcp")
    INSTANCE = os.path.expanduser("~/Documents/curseforge/minecraft/Instances/Groid Pack OG/mods")
    CLIENT = os.path.expanduser("~/Library/Application Support/minecraft/versions/1.20.1/1.20.1.jar")
    PYTHON = os.path.join(MCP, ".venv/bin/python")
if not os.path.exists(PYTHON):
    PYTHON = sys.executable
JARS = [
    "L_Enders_Cataclysm-3.31.jar", "Dungeon Now Loading-forge-1.20.1-2.2.jar",
    "legendarymonsters-2.2.4 MC 1.20.1.jar", "The_Graveyard_3.1_(FORGE)_for_1.20.1.jar",
    "eeeabsmobs-1.20.1-0.98.1.jar", "alexscaves-2.0.2.jar", "ancient_forgemastery-1.5.0-forge-1.20.1.jar",
    "twilightforest-1.20.1-4.3.2508-universal.jar",
    "dungeons2-1.20.1-3.0.0.jar", "LostArchitects-forge-1.0.4.jar", "epic-structures-dungeons-1.2.5.jar",
    "Easy Dungeons 1.0.0 - 1.20.1.jar", "dungeons_enhanced-1.20.1-5.4.3.jar",
    "DungeonsArise-1.20.x-2.1.58-release.jar", "Trials-Final.jar",
]


def env():
    e = dict(os.environ)
    e["MC_CLIENT_JAR"] = CLIENT
    assets = [os.path.join(ROOT, "src/main/resources")] + [os.path.join(INSTANCE, j) for j in JARS]
    e["MCSTRUCT_EXTRA_ASSETS"] = os.pathsep.join(p for p in assets if os.path.exists(p))
    e["MCSTRUCT_WORKSPACE"] = os.path.join(os.path.expanduser("~"), "minecraft-structures")
    return e


async def run(path, command, out, cut, view, scale, y, top):
    from mcp import ClientSession
    from mcp.client.stdio import StdioServerParameters, stdio_client

    name = os.path.splitext(os.path.basename(path))[0]
    params = StdioServerParameters(command=PYTHON, args=["-m", "mcstructure_mcp.server"], env=env())
    async with stdio_client(params) as (read, write):
        async with ClientSession(read, write) as s:
            await s.initialize()
            r = await s.call_tool("open_structure", {"path": os.path.abspath(path), "name": name})
            print(text(r))
            if command == "info":
                print(text(await s.call_tool("structure_info", {"name": name, "top": top})))
            elif command == "walk":
                print(text(await s.call_tool("check_walkable", {"name": name})))
            elif command == "text":
                print(text(await s.call_tool("layer_text", {"name": name, "y": y})))
            elif command == "layer":
                res = await s.call_tool("render_layer", {"name": name, "y": y})
                save(res, out, f"{name}-layer{y}.png")
            elif command == "render":
                for v in view:
                    res = await s.call_tool("render", {"name": name, "view": v, "cut_y": cut, "scale": scale})
                    save(res, out, f"{name}-{v}" + (f"-y{cut}" if cut is not None else "") + ".png")


def text(result):
    return "\n".join(c.text for c in result.content if c.type == "text")


def save(result, out, filename):
    for c in result.content:
        if c.type == "image":
            os.makedirs(out, exist_ok=True)
            p = os.path.join(out, filename)
            with open(p, "wb") as f:
                f.write(base64.b64decode(c.data))
            print("wrote", p)


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("command", choices=("info", "walk", "render", "layer", "text"))
    a.add_argument("room")
    a.add_argument("--out", default=os.path.join(ROOT, "build/mcp-renders"))
    a.add_argument("--cut", type=int, default=None)
    a.add_argument("--view", default="se,nw")
    a.add_argument("--scale", type=int, default=24)
    a.add_argument("--y", type=int, default=2)
    a.add_argument("--top", type=int, default=25)
    o = a.parse_args()
    asyncio.run(run(o.room, o.command, o.out, o.cut, [v for v in o.view.split(",") if v], o.scale, o.y, o.top))
