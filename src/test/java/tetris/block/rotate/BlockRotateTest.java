package tetris.block.rotate;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import tetris.block.data.BlockData;
import tetris.block.data.CurrentBlock;
import tetris.block.move.BlockController;
import tetris.gamescene.GameProgress;
import tetris.gamescene.board.GameBoard;
import tetris.gamescene.score.GameScore;
import org.junit.jupiter.api.Test;
import tetris.settings.GameSettings.Difficulty;

class BlockRotateTest {
    @Test
    void rotatesShapeClockwiseAndCounterclockwise() {
        boolean[][] original = {
            {true, false, false},
            {true, true, true}
        };
        BlockData data = new BlockData(original, 3, 2);
        GameBoard gameBoard = new GameBoard(0);
        CurrentBlock current = new CurrentBlock(
                data, null, null, true, false, gameBoard, () -> {});
        GameProgress progress = new GameProgress();
        BlockController controller = new BlockController(
                current, new GameScore(progress), progress, Difficulty.NORMAL);

        controller.RotateClock();
        assertArrayEquals(new boolean[][] {{true, true}, {true, false}, {true, false}},
                data.GetShape());
        controller.RotateCounterClock();
        assertArrayEquals(original, data.GetShape());
    }

    @Test
    void kicksRotationRightWhenAdjacentPositionIsFree() {
        boolean[][] original = {
            {true, false, false},
            {true, true, true}
        };
        BlockData data = new BlockData(original, 3, 2);
        GameBoard gameBoard = new GameBoard(0);
        CurrentBlock current = new CurrentBlock(
                data, null, null, true, false, gameBoard, () -> {});
        gameBoard.GetBoard()[4][3].setBlock(true);
        GameProgress progress = new GameProgress();
        BlockController controller = new BlockController(
                current, new GameScore(progress), progress, Difficulty.NORMAL);

        controller.RotateClock();

        assertArrayEquals(new boolean[][] {
            {true, true},
            {true, false},
            {true, false}
        }, data.GetShape());
        assertEquals(4, data.GetX());
    }

    @Test
    void kicksRotationLeftWhenRightAndOriginalPositionsAreBlocked() {
        boolean[][] original = {
            {true, false, false},
            {true, true, true}
        };
        BlockData data = new BlockData(original, 3, 2);
        GameBoard gameBoard = new GameBoard(0);
        CurrentBlock current = new CurrentBlock(
                data, null, null, true, false, gameBoard, () -> {});
        gameBoard.GetBoard()[4][3].setBlock(true);
        gameBoard.GetBoard()[4][4].setBlock(true);
        GameProgress progress = new GameProgress();
        BlockController controller = new BlockController(
                current, new GameScore(progress), progress, Difficulty.NORMAL);

        controller.RotateClock();

        assertArrayEquals(new boolean[][] {
            {true, true},
            {true, false},
            {true, false}
        }, data.GetShape());
        assertEquals(2, data.GetX());
    }

    @Test
    void kicksHorizontalLineRotationWhenItsVerticalPositionIsBlocked() {
        BlockData data = new BlockData(
                new boolean[][] {{true, true, true, true}}, 3, 2);
        GameBoard gameBoard = new GameBoard(0);
        CurrentBlock current = new CurrentBlock(
                data, null, null, true, false, gameBoard, () -> {});
        gameBoard.GetBoard()[3][3].setBlock(true);
        GameProgress progress = new GameProgress();
        BlockController controller = new BlockController(
                current, new GameScore(progress), progress, Difficulty.NORMAL);

        controller.RotateClock();

        assertArrayEquals(new boolean[][] {
            {true},
            {true},
            {true},
            {true}
        }, data.GetShape());
        assertEquals(4, data.GetX());
    }

    @Test
    void keepsOriginalShapeAndPositionWhenAllKickPositionsAreBlocked() {
        boolean[][] original = {
            {true, false, false},
            {true, true, true}
        };
        BlockData data = new BlockData(original, 3, 2);
        GameBoard gameBoard = new GameBoard(0);
        CurrentBlock current = new CurrentBlock(
                data, null, null, true, false, gameBoard, () -> {});
        for (int col = 0; col <= 6; col++) {
            gameBoard.GetBoard()[4][col].setBlock(true);
        }
        GameProgress progress = new GameProgress();
        BlockController controller = new BlockController(
                current, new GameScore(progress), progress, Difficulty.NORMAL);

        controller.RotateClock();

        assertArrayEquals(original, data.GetShape());
        assertEquals(3, data.GetX());
    }

    @Test
    void keepsOriginalShapeWhenRotationWouldCrossBoardBoundary() {
        boolean[][] original = {
            {true, false, false},
            {true, true, true}
        };
        BlockData data = new BlockData(original, 3, 18);
        GameBoard gameBoard = new GameBoard(0);
        CurrentBlock current = new CurrentBlock(
                data, null, null, true, false, gameBoard, () -> {});
        GameProgress progress = new GameProgress();
        BlockController controller = new BlockController(
                current, new GameScore(progress), progress, Difficulty.NORMAL);

        controller.RotateClock();

        assertArrayEquals(original, data.GetShape());
    }
}
