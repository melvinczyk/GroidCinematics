"""Parts shared by the delve's room makers beyond what delve_kit offers (see docs/delve/ROOMS.md, "Designing a room")."""


def spiral(R, x0, z0, x1, z1, y0, a, b, c, stairs, deck, fill, rail=None):
    """A square spiral stair round the open well of the box (x0, z0)-(x1, z1), whose floor is at y0 and which must already be carved: three flights
    two wide up the walls, {a} steps along the north wall climbing east, {b} down the east side climbing south, {c} along the south wall climbing
    west, to a gallery ring at the top (west, north and east strips) round the well. {fill}: the mass under landings and the first flight.
    The box must be at least a+3 wide and b+4 deep. Returns the gallery's floor height. {rail}: a wall block along the well's edge on the
    gallery (the stair's arrival left open)."""
    ya = y0 + a
    R.flight(x0, z0, "east", y0, ya, width=2, name=stairs)
    for x in range(x0 + a, x1 + 1):
        for z in (z0, z0 + 1):
            for y in range(y0, ya): R.mix(x, y, z, fill)
            R.mix(x, ya, z, deck)
    yb = ya + b
    R.flight(x1 - 1, z0 + 2, "south", ya, yb, width=2, name=stairs)
    for x in (x1 - 1, x1):
        for z in range(z0 + 2 + b, z1 + 1):
            for y in range(y0 + 1, yb): R.mix(x, y, z, fill)
            R.mix(x, yb, z, deck)
    yc = yb + c
    R.flight(x1 - 2, z1 - 1, "west", yb, yc, width=2, name=stairs)
    for z in range(z0, z1 + 1):
        for x in (x0, x0 + 1):
            if not R.get(x, yc, z).endswith("stairs"): R.mix(x, yc, z, deck)               # the last flight's top step stays a stair
    for x in range(x0 + 2, x1 + 1):
        for z in (z0, z0 + 1): R.mix(x, yc, z, deck)
    for z in range(z0 + 2, z1 + 1):
        for x in (x1 - 1, x1): R.mix(x, yc, z, deck)
    if rail:
        for x in range(x0 + 2, x1 - 1): R.set(x, yc + 1, z0 + 2, rail)
        for z in range(z0 + 2, z1 - 3): R.set(x1 - 2, yc + 1, z, rail)
        for z in range(z0 + 2, z1 - 1): R.set(x0 + 2, yc + 1, z, rail)
    return yc
