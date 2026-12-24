package in.food.swiggyCloneBackend.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class PaginationUtils {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;

    private PaginationUtils() {
    }

    public static Pageable createPageable(
            Integer page,
            Integer size) {

        int safePage = (page == null || page < 0)
                ? DEFAULT_PAGE
                : page;

        int safeSize = (size == null || size < 1)
                ? DEFAULT_SIZE
                : Math.min(size, MAX_SIZE);

        return PageRequest.of(safePage, safeSize);
    }
}