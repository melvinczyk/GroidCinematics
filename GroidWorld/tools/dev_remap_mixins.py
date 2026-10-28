"""Dev client only: a copy of a pack mod jar whose mixins name Minecraft by SRG (m_123_, f_456_) with no refmap (Architectury mods such as
Simply Swords), renamed to the official names the dev client runs on, so it loads in runClient. The pack's own jar is never touched.

    python tools/dev_remap_mixins.py libs/simplyswords-forge-neoforge-1.70.2-1.20.1.jar libs/simplyswords-forge-neoforge-1.70.2-1.20.1-dev.jar

Needs GroidWorld/build/createSrgToMcp/output.srg (any ./gradlew build makes it). Every SRG member name in every class's constant pool is replaced.
"""
import os
import re
import struct
import sys
import zipfile

SRG = re.compile(rb"\b([mf]_\d+_)\b")


def mapping(path):
    names = {}
    for line in open(path, encoding="utf-8"):
        parts = line.split()
        if parts[0] == "MD:":
            names[parts[1].rsplit("/", 1)[1]] = parts[3].rsplit("/", 1)[1]
        elif parts[0] == "FD:":
            names[parts[1].rsplit("/", 1)[1]] = parts[2].rsplit("/", 1)[1]
    return {k.encode(): v.encode() for k, v in names.items()}


def remap_class(data, names):
    out = bytearray(data[:10])
    count = struct.unpack(">H", data[8:10])[0]
    i, idx = 10, 1
    while idx < count:
        tag = data[i]
        if tag == 1:
            n = struct.unpack(">H", data[i + 1:i + 3])[0]
            s = SRG.sub(lambda m: names.get(m.group(1), m.group(1)), data[i + 3:i + 3 + n])
            out += bytes([1]) + struct.pack(">H", len(s)) + s
            i += 3 + n
        else:
            size = {3: 5, 4: 5, 5: 9, 6: 9, 7: 3, 8: 3, 9: 5, 10: 5, 11: 5, 12: 5, 15: 4, 16: 3, 17: 5, 18: 5, 19: 3, 20: 3}[tag]
            out += data[i:i + size]
            i += size
            if tag in (5, 6):
                idx += 1
        idx += 1
    out += data[i:]
    return bytes(out)


def main(src, dst, srg=os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "build", "createSrgToMcp", "output.srg")):
    names = mapping(srg)
    with zipfile.ZipFile(src) as zin, zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)
            if item.filename.endswith(".class"):
                data = remap_class(data, names)
            zout.writestr(item, data)


if __name__ == "__main__":
    main(*sys.argv[1:])
