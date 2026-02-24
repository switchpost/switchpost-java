/*
 * Copyright 2026 SwitchPost Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package run.switchpost.internal;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import run.switchpost.models.ListParams;
import run.switchpost.models.ListResponse;

/**
 * A lazy, auto-paginating iterator that fetches pages on demand using offset-based pagination.
 *
 * @param <T> the element type
 */
public final class AutoPagingIterator<T> implements Iterator<T> {

  private static final int DEFAULT_LIMIT = 50;

  private final Function<ListParams, ListResponse<T>> pageFetcher;
  private ListParams nextParams;
  private List<T> currentPage;
  private int indexInPage;
  private boolean hasMorePages;

  public AutoPagingIterator(
      ListParams initialParams, Function<ListParams, ListResponse<T>> pageFetcher) {
    this.pageFetcher = pageFetcher;
    this.nextParams = initialParams;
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
    ListResponse<T> response = pageFetcher.apply(nextParams);
    currentPage = response.items() != null ? response.items() : List.of();
    indexInPage = 0;

    if (currentPage.isEmpty()) {
      hasMorePages = false;
      return;
    }

    int currentOffset = nextParams.offset() != null ? nextParams.offset() : 0;
    int nextOffset = currentOffset + currentPage.size();
    int limit = nextParams.limit() != null ? nextParams.limit() : DEFAULT_LIMIT;

    if (response.total() != null && nextOffset >= response.total()) {
      hasMorePages = false;
    } else if (currentPage.size() < limit) {
      hasMorePages = false;
    } else {
      hasMorePages = true;
      nextParams = ListParams.builder().offset(nextOffset).limit(limit).build();
    }
  }
}
