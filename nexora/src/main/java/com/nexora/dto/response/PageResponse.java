package com.nexora.dto.response;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

/** Keeps the original page envelope independent of Spring's PageImpl serializer. */
public record PageResponse<T>(
  List<T> content,
  Paging pageable,
  long totalElements,
  int totalPages,
  boolean last,
  int size,
  int number,
  SortInfo sort,
  int numberOfElements,
  boolean first,
  boolean empty
) {
  public record SortInfo(boolean sorted, boolean empty, boolean unsorted) {}

  public record Paging(
    int pageNumber,
    int pageSize,
    SortInfo sort,
    long offset,
    boolean paged,
    boolean unpaged
  ) {}

  public static <T> PageResponse<T> from(Page<T> p) {
    Sort s = p.getSort();
    SortInfo info = new SortInfo(s.isSorted(), s.isEmpty(), s.isUnsorted());
    return new PageResponse<>(
      p.getContent(),
      new Paging(
        p.getNumber(),
        p.getSize(),
        info,
        p.getPageable().getOffset(),
        true,
        false
      ),
      p.getTotalElements(),
      p.getTotalPages(),
      p.isLast(),
      p.getSize(),
      p.getNumber(),
      info,
      p.getNumberOfElements(),
      p.isFirst(),
      p.isEmpty()
    );
  }
}
