package org.mosh4j.terminal;

/**
 * A single cell in the terminal framebuffer: character data and display attributes.
 */
public final class Cell {

    private final int[] codePoints;
    private final int width;
    private final int foreground;
    private final int background;
    private final int renditions;

    /**
     * 构造Cell实例
     *
     * @param codePoints 代码Points
     * @param width 宽度
     * @param foreground foreground
     * @param background background
     * @param renditions renditions
     */
    public Cell(int[] codePoints, int width, int foreground, int background, int renditions) {
        this.codePoints = codePoints == null ? new int[0] : codePoints.clone();
        this.width = width;
        this.foreground = foreground;
        this.background = background;
        this.renditions = renditions;
    }

    /**
     * 获取blank
     *
     * @return 处理结果
     */
    public static Cell blank() {
        return new Cell(new int[] { ' ' }, 1, 0, 0, 0);
    }

    /**
     * 获取代码Points
     *
     * @return 获取到的代码Points
     */
    public int[] getCodePoints() {
        return codePoints.clone();
    }

    /**
     * 获取宽度
     *
     * @return 获取到的宽度
     */
    public int getWidth() {
        return width;
    }

    /**
     * 获取Foreground
     *
     * @return 获取到的Foreground
     */
    public int getForeground() {
        return foreground;
    }

    /**
     * 获取Background
     *
     * @return 获取到的Background
     */
    public int getBackground() {
        return background;
    }

    /**
     * 获取Renditions
     *
     * @return 获取到的Renditions
     */
    public int getRenditions() {
        return renditions;
    }

    /**
     * 判断是否为Blank
     *
     * @return 是否满足条件
     */
    public boolean isBlank() {
        return codePoints.length == 1 && codePoints[0] == ' ' && width == 1;
    }
}
