package com.groid.cinematics;

import com.groid.cinematics.memory.Maze;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MazeTest {
    /** As the Labyrinth does: the goal far from the start, then two ways round any one cell between start, goal and exit. */
    @Test void oneHunterCanNeverShutTheWay() {
        for (long seed = 0; seed < 300; seed++) {
            RandomSource rnd = RandomSource.create(seed);
            Maze m = new Maze(BlockPos.ZERO);
            m.generate(rnd);
            int sx = 0, sy = Maze.N / 2, ex = Maze.N - 1, ey = m.exitRow();
            int[][] d = m.distances(sx, sy);
            int px = 0, py = 0, best = -1;
            for (int x = 0; x < Maze.N; x++)
                for (int y = 0; y < Maze.N; y++)
                    if (d[x][y] > best && Math.abs(x - ex) + Math.abs(y - ey) > 5) { best = d[x][y]; px = x; py = y; }
            m.twoWays(px, py, ex, ey, rnd);
            m.twoWays(sx, sy, px, py, rnd);
            assertTrue(m.connected(), "seed " + seed);
            assertTrue(m.doors(px, py) >= 2, "goal a dead end, seed " + seed);
            assertNull(m.cut(px, py, ex, ey), "goal to exit, seed " + seed);
            assertNull(m.cut(sx, sy, px, py), "start to goal, seed " + seed);
        }
    }
}
