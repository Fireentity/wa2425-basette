package it.unipd.dei.webapp.bean;

import it.unipd.dei.webapp.resource.entities.Match;
import java.util.List;

/**
 * A tiny JavaBean to carry one “page” of matches
 */
public class MatchHistoryPage {

    private final List<Match> matches;
    private final int pageNumber;
    private final int pageSize;
    private final boolean hasPrevious;
    private final boolean hasNext;

    public MatchHistoryPage(List<Match> matches,
                            int pageNumber,
                            int pageSize,
                            boolean hasPrevious,
                            boolean hasNext) {
        this.matches = matches;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.hasPrevious = hasPrevious;
        this.hasNext = hasNext;
    }

    public boolean isHasNext() {
        return hasNext;
    }

    public List<Match> getMatches() {
        return matches;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public boolean isHasPrevious() {
        return hasPrevious;
    }

}
