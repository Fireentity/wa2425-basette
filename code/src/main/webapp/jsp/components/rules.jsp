<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="modal" id="rulesModal" tabindex="-1">
    <div class="modal-dialog modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-body d-flex flex-column">
                <p class="text-primary">Klotski is a sliding block puzzle
                    where rectangular blocks of different
                    sizes are arranged within a 4 × 5 grid. Among these blocks,
                    one is special (usually the largest), and your objective is to slide it into the designated
                    goal area at the bottom of the board.

                    You can only move the blocks horizontally or vertically.
                    Lifting or rotating is not allowed.
                    Solve the puzzle with the fewest moves and in the
                    shortest possible time.
                </p>
                <span class="mx-auto klotski-cursor-pointer text-secondary" data-bs-dismiss="modal" aria-label="Close">
                    <i class="text-secondary fa-solid fa-x"></i>
                </span>
            </div>
        </div>
    </div>
</div>