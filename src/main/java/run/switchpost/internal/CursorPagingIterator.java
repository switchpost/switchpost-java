package run.switchpost.internal;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import run.switchpost.models.CursorListParams;
import run.switchpost.models.CursorListResponse;

/**
 * A lazy, auto-paginating iterator that fetches pages on demand using cursor-based pagination.
 *
 * @param <T> the element type
 */
public final class CursorPagingIterator<T> implements Iterator<T> {

  private final Function<CursorListParams, CursorListResponse<T>> pageFetcher;
  private final int limit;
  private CursorListParams nextParams;
  private List<T> currentPage;
  private int indexInPage;
  private boolean hasMorePages;

  public CursorPagingIterator(
      CursorListParams initialParams,
      Function<CursorListParams, CursorListResponse<T>> pageFetcher) {
    this.pageFetcher = pageFetcher;
    this.nextParams = initialParams;
    this.limit = initialParams.limit() != null ? initialParams.limit() : 50;
    this.currentPage = List.of();
    this.indexInPage = 0;
    this.hasMorePages = true;
  }

  @Override
  public boolean hasNext() {
    if (indexInPage < currentPage.size()) {
      return true;
    }
    if (!hasMorePages) {
      return false;
    }
    fetchNextPage();
    return !currentPage.isEmpty();
  }

  @Override
  public T next() {
    if (!hasNext()) {
      throw new NoSuchElementException();
    }
    return currentPage.get(indexInPage++);
  }

  private void fetchNextPage() {
    CursorListResponse<T> response = pageFetcher.apply(nextParams);
    currentPage = response.items() != null ? response.items() : List.of();
    indexInPage = 0;

    if (currentPage.isEmpty() || !response.hasMore()) {
      hasMorePages = false;
      return;
    }

    String nextCursor = response.nextCursor();
    if (nextCursor == null || nextCursor.isEmpty()) {
      hasMorePages = false;
    } else {
      hasMorePages = true;
      nextParams = CursorListParams.builder().after(nextCursor).limit(limit).build();
    }
  }
}
