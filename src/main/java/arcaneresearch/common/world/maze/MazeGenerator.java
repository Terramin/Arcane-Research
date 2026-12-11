package arcaneresearch.common.world.maze;

import java.util.ArrayList;
import java.util.Iterator;

import net.minecraft.util.RandomSource;

public class MazeGenerator {
    int width;
    int height;
    long seed;
    RandomSource rand;
    public int[][] grid;

    private final java.util.Random shuffleRand = new java.util.Random();

    public static final int N = 1;
    public static final int S = 2;
    public static final int E = 4;
    public static final int W = 8;
    public static final int A = 16;
    public static final int B = 32;

    public static int getOPP(int in) {
        return switch (in) {
            case 1 -> 2;
            case 2 -> 1;
            case 4 -> 8;
            case 8 -> 4;
            default -> -99;
        };
    }

    public static int getDX(int in) {
        return switch (in) {
            case 1, 2 -> 0;
            case 4 -> 1;
            case 8 -> -1;
            default -> -99;
        };
    }

    public static int getDY(int in) {
        return switch (in) {
            case 1 -> -1;
            case 2 -> 1;
            case 4, 8 -> 0;
            default -> -99;
        };
    }

    public MazeGenerator(int width, int height, long seed) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("Maze dimensions must not be negative");
        }
        this.width = width;
        this.height = height;
        this.seed = seed;
        this.rand = RandomSource.create(seed);
        this.grid = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                this.grid[y][x] = 0;
            }
        }
    }

    private static class Loc {
        int x;
        int y;

        Loc(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    public boolean generate() {
        if (this.width < 3 || this.height < 3) {
            return false;
        }

        int bx = 0;
        int by = 0;
        switch (this.rand.nextInt(4)) {
            case 1: bx = this.width - 2; by = this.height - 2; break;
            case 2: bx = this.width - 2;
                break;
            case 3:
                by = this.height - 2; break;
            default: break;
        }
        this.grid[by][bx] = 512;
        this.grid[by][bx + 1] = 768;
        this.grid[by + 1][bx] = 1024;
        this.grid[by + 1][bx + 1] = 1280;

        int px = 1 + this.width / 2;
        int py = 1 + this.height / 2;
        this.grid[py][px] = 256;

        ArrayList<Loc> cells = new ArrayList<>();
        int l = (this.width + this.height) / 4;
        for (int z = 0; z < l; z++) {
            int w = 1 + this.rand.nextInt(3);
            // Clamp w so that (width - w) and (height - w) stay > 0,
            // preventing nextInt(0) IllegalArgumentException.
            int maxW = Math.min(this.width - 1, this.height - 1);
            if (w > maxW) {
                w = maxW;
            }
            if (w < 1) {
                w = 1;
            }
            if (w > 2) {
                l--;
            }
            int qq = this.rand.nextInt(this.width - w);
            int ww = this.rand.nextInt(this.height - w);
            for (int a = qq; a < qq + w; a++) {
                for (int b = ww; b < ww + w; b++) {
                    if (this.grid[b][a] == 0) {
                        this.grid[b][a] = -1;
                    }
                }
            }
        }

        int[] directions = {1, 2, 4, 8};
        shuffle(directions);

        int dir0 = directions[0];
        int xx = px + getDX(dir0);
        int yy = py + getDY(dir0);
        if (xx < 1 || xx >= this.width - 1 || yy < 1 || yy >= this.height - 1) {
            return false;
        }
        this.grid[py][px] = this.grid[py][px] | dir0;
        if (this.grid[yy][xx] < 0) {
            this.grid[yy][xx] = 0;
        }
        this.grid[yy][xx] = this.grid[yy][xx] | getOPP(dir0);
        cells.add(new Loc(xx, yy));

        boolean success = false;
        while (!cells.isEmpty()) {
            int index = getNextIndex(cells.size());
            int x = cells.get(index).x;
            int y = cells.get(index).y;
            shuffle(directions);
            boolean carved = false;
            for (int direction : directions) {
                int dir = direction;
                int nx = x + getDX(dir);
                int ny = y + getDY(dir);
                if (0 < nx && nx < this.width - 1 && 0 < ny && ny < this.height - 1) {
                    if (this.grid[ny][nx] == 0) {
                        this.grid[y][x] = this.grid[y][x] | dir;
                        this.grid[ny][nx] = this.grid[ny][nx] | getOPP(dir);
                        cells.add(new Loc(nx, ny));
                        carved = true;
                    }
                    if (carved) {
                        success = true;
                        break;
                    }
                }
            }
            if (!carved) {
                cells.remove(index);
            }
        }
        if (!success) {
            return false;
        }

        for (int aa = 0; aa < this.height; aa++) {
            for (int bb = 0; bb < this.width; bb++) {
                if (this.grid[aa][bb] < 0) {
                    this.grid[aa][bb] = 0;
                }
            }
        }

        shuffle(directions);
        for (int direction : directions) {
            int dir = direction;
            int nx = px + getDX(dir);
            int ny = py + getDY(dir);
            if (0 < nx && nx < this.width - 1 && 0 < ny && ny < this.height - 1
                    && this.grid[ny][nx] > 0 && this.rand.nextBoolean()) {
                this.grid[ny][nx] = this.grid[ny][nx] | getOPP(dir);
                this.grid[py][px] = this.grid[py][px] | dir;
            }
        }

        shuffle(directions);
        boolean connected = false;
        int ax;
        outer:
        for (ax = 0; ax < 2; ax++) {
            for (int ay = 0; ay < 2; ay++) {
                for (int direction : directions) {
                    int dir = direction;
                    int nx = bx + ax + getDX(dir);
                    int ny = by + ay + getDY(dir);
                    if (0 < nx && nx < this.width - 1 && 0 < ny && ny < this.height - 1
                            && this.grid[ny][nx] > 0
                            && new Cell((short) this.grid[ny][nx]).feature == 0) {
                        this.grid[ny][nx] = this.grid[ny][nx] | getOPP(dir);
                        this.grid[by + ay][bx + ax] = this.grid[by + ay][bx + ax] | dir;
                        connected = true;
                        break outer;
                    }
                }
            }
        }

        if (!connected) {
            int[] directions2 = {1, 2, 4, 8};
            shuffle(directions2);
            success = false;
            outer2:
            for (int m = 0; m < 2; m++) {
                for (int ay = 0; ay < 2; ay++) {
                    for (int dir2 : directions2) {
                        int qx = bx + m + getDX(dir2);
                        int qy = by + ay + getDY(dir2);
                        if (0 < qx && qx < this.width - 1 && 0 < qy && qy < this.height - 1
                                && this.grid[qy][qx] == 0) {
                            cells.add(new Loc(qx, qy));
                            while (!cells.isEmpty()) {
                                int index = getNextIndex(cells.size());
                                int x = cells.get(index).x;
                                int y = cells.get(index).y;
                                shuffle(directions);
                                boolean carved = false;
                                for (int direction : directions) {
                                    int dir = direction;
                                    int nx = x + getDX(dir);
                                    int ny = y + getDY(dir);
                                    if (0 < nx && nx < this.width - 1 && 0 < ny && ny < this.height - 1) {
                                        if (this.grid[ny][nx] == 0) {
                                            this.grid[y][x] = this.grid[y][x] | dir;
                                            this.grid[y][x] = this.grid[y][x] | 0x6300;
                                            this.grid[ny][nx] = this.grid[ny][nx] | getOPP(dir);
                                            this.grid[ny][nx] = this.grid[ny][nx] | 0x6300;
                                            cells.add(new Loc(nx, ny));
                                            carved = true;
                                        } else if (new Cell((short) this.grid[ny][nx]).feature == 0) {
                                            this.grid[y][x] = this.grid[y][x] | dir;
                                            this.grid[ny][nx] = this.grid[ny][nx] | getOPP(dir);
                                            this.grid[qy][qx] = this.grid[qy][qx] | getOPP(dir2);
                                            this.grid[by + ay][bx + m] = this.grid[by + ay][bx + m] | dir2;
                                            success = true;
                                            break outer2;
                                        }
                                        if (carved) {
                                            break;
                                        }
                                    }
                                }
                                if (!carved) {
                                    cells.remove(index);
                                }
                            }
                        }
                    }
                }
            }
            if (!success) {
                return false;
            }
        }

        for (int i = 0; i < this.height; i++) {
            for (int bb = 0; bb < this.width; bb++) {
                Cell cell = new Cell((short) this.grid[i][bb]);
                if (cell.feature == 99) {
                    cell.feature = 0;
                    this.grid[i][bb] = cell.pack();
                }
            }
        }

        ArrayList<CellLoc> deadEndsloc = new ArrayList<>();
        for (int k = 0; k < this.height; k++) {
            for (int bb = 0; bb < this.width; bb++) {
                Cell cell = new Cell((short) this.grid[k][bb]);
                int exits = (cell.north ? 1 : 0) + (cell.south ? 1 : 0)
                        + (cell.east ? 1 : 0) + (cell.west ? 1 : 0);
                if (exits == 1 && cell.feature == 0) {
                    deadEndsloc.add(new CellLoc(k, bb));
                }
            }
        }
        if (deadEndsloc.isEmpty()) {
            return false;
        }
        int r = this.rand.nextInt(deadEndsloc.size());
        CellLoc ll = deadEndsloc.get(r);
        Cell c = new Cell((short) this.grid[ll.x][ll.z]);
        c.feature = 6;
        this.grid[ll.x][ll.z] = c.pack();
        deadEndsloc.remove(r);

        if (!deadEndsloc.isEmpty()) {
            int count = 0;
            while (count < deadEndsloc.size() / 2) {
                int m = this.rand.nextInt(deadEndsloc.size());
                CellLoc cellLoc = deadEndsloc.get(m);
                Cell cell = new Cell((short) this.grid[cellLoc.x][cellLoc.z]);
                if (cell.feature == 0) {
                    cell.feature = (byte) (7 + this.rand.nextInt(3));
                    this.grid[cellLoc.x][cellLoc.z] = cell.pack();
                    deadEndsloc.remove(m);
                    count++;
                }
            }
        }

        for (int j = 0; j < this.height; j++) {
            for (int bb = 0; bb < this.width; bb++) {
                c = new Cell((short) this.grid[j][bb]);
                if (c.feature == 0 && (c.north || c.south || c.west || c.east)
                        && this.rand.nextInt(25) == 0) {
                    switch (this.rand.nextInt(8)) {
                        case 0: c.feature = 8; break;
                        case 1: c.feature = 10; break;
                        case 2:
                        case 3: c.feature = 11; break;
                        case 4:
                        case 5: c.feature = 12; break;
                        case 6: c.feature = 13; break;
                        case 7: c.feature = 14; break;
                        default: break;
                    }
                    this.grid[j][bb] = c.pack();
                }
            }
        }

        // Turret rooms were far too rare compared to the original, which gave
        // feature 10 to roughly a tenth of the maze. Roll them separately so the
        // other special rooms keep their tuned frequency.
        for (int j = 0; j < this.height; j++) {
            for (int bb = 0; bb < this.width; bb++) {
                c = new Cell((short) this.grid[j][bb]);
                if (c.feature == 0 && (c.north || c.south || c.west || c.east)
                        && this.rand.nextInt(10) == 0) {
                    c.feature = 10;
                    this.grid[j][bb] = c.pack();
                }
            }
        }

        // Passage rooms carry the random centerpieces (portal, guardians, obelisk,
        // liquids, taint). Give them their own roll so several appear per maze.
        for (int j = 0; j < this.height; j++) {
            for (int bb = 0; bb < this.width; bb++) {
                c = new Cell((short) this.grid[j][bb]);
                if (c.feature == 0 && (c.north || c.south || c.west || c.east)
                        && this.rand.nextInt(20) == 0) {
                    c.feature = 11;
                    this.grid[j][bb] = c.pack();
                }
            }
        }
        return true;
    }

    /**
     * Same Fisher-Yates sequence as Collections.shuffle(List, Random), but on an int[]
     * so the up-to-1000 generation attempts do not allocate boxed Integer lists.
     */
    private void shuffle(int[] array) {
        this.shuffleRand.setSeed(this.rand.nextLong());
        for (int i = array.length; i > 1; i--) {
            int j = this.shuffleRand.nextInt(i);
            int tmp = array[i - 1];
            array[i - 1] = array[j];
            array[j] = tmp;
        }
    }

    private int getNextIndex(int ceil) {
        float r = this.rand.nextFloat();
        if (r <= 0.45F) {
            return ceil - 1;
        }
        if (r <= 0.9F) {
            return this.rand.nextInt(ceil);
        }
        return 0;
    }
}