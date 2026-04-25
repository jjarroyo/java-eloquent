package com.eloquent.pagination;

import java.util.List;

/**
 * Wraps a paginated result set with metadata.
 *
 * @param <T> the model type
 */
public class Paginator<T> {

    private final List<T> data;
    private final int     currentPage;
    private final int     perPage;
    private final long    total;

    public Paginator(List<T> data, int currentPage, int perPage, long total) {
        this.data        = data;
        this.currentPage = currentPage;
        this.perPage     = perPage;
        this.total       = total;
    }

    // ── Accessors ───────────────────────────────────────────────────────────

    public List<T> getData()        { return data; }
    public int     getCurrentPage() { return currentPage; }
    public int     getPerPage()     { return perPage; }
    public long    getTotal()       { return total; }
    public int     getLastPage()    { return (int) Math.ceil((double) total / perPage); }
    public boolean hasNextPage()    { return currentPage < getLastPage(); }
    public boolean hasPrevPage()    { return currentPage > 1; }

    @Override
    public String toString() {
        return String.format("Paginator{page=%d/%d, perPage=%d, total=%d, count=%d}",
            currentPage, getLastPage(), perPage, total, data.size());
    }
}
