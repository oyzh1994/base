package org.mosh4j.terminal;

/**
 * Terminal framebuffer: width x height grid of cells, cursor position, and optional title.
 */
public interface Framebuffer {

    /**
     * 获取宽度
     *
     * @return 获取到的宽度
     */
    int getWidth();

    /**
     * 获取高度
     *
     * @return 获取到的高度
     */
    int getHeight();

    /**
     * 获取单元格
     *
     * @param row 行
     * @param col col
     * @return 获取到的单元格
     */
    Cell getCell(int row, int col);

    /**
     * 获取Cursor行
     *
     * @return 获取到的Cursor行
     */
    int getCursorRow();

    /**
     * 获取CursorCol
     *
     * @return 获取到的CursorCol
     */
    int getCursorCol();

    /**
     * 判断是否为CursorVisible
     *
     * @return 是否满足条件
     */
    boolean isCursorVisible();

    /**
     * 获取Title
     *
     * @return 获取到的Title
     */
    String getTitle();

    /**
     * Apply host output bytes (e.g. ANSI sequences + plain text) to update the framebuffer.
     * This is the minimal "apply" for SSP: interpret bytes and mutate state.
     *
     * @param bytes 字节数组
     */
    void feedHostBytes(byte[] bytes);

    /**
     * Serialize current framebuffer state to bytes (for diff/state sync). Minimal implementation
     * may return a simple encoding (e.g. row-by-row cell data).
     */
    byte[] toStateBytes();

    /**
     * Replace state from bytes (inverse of toStateBytes). Used when applying a diff that references
     * a full state.
     *
     * @param bytes 字节数组
     */
    void fromStateBytes(byte[] bytes);
}
