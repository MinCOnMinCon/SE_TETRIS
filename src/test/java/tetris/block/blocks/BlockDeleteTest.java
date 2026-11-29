package tetris.block.blocks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import tetris.block.data.BlockData;
import tetris.block.data.ColorType;
import tetris.block.data.CurrentBlock;
import tetris.block.data.ItemType;
import tetris.block.data.PatternType;
import tetris.block.move.BlockMove;
import tetris.gamescene.GameProgress;
import tetris.gamescene.blockqueue.BlockQueue;
import tetris.gamescene.board.BoardElement;
import tetris.gamescene.board.GameBoard;
import tetris.gamescene.score.GameScore;
import tetris.settings.GameSettings.Difficulty;
import tetris.settings.GameSettings.GameMode;

class BlockDeleteTest {
    @Test
    void findsAndClearsCompleteSingleRowAndAwardsLineScore() {
        BoardElement[][] board = new GameBoard(0).GetBoard();
        for (BoardElement element : board[19]) {
            element.setBlock(true);
        }
        GameProgress progress = new GameProgress();
        GameScore score = new GameScore(progress);

        assertEquals(19, BlockDelete.FindDelLines(board)[0]);
        BlockDelete.DelCompleteLines(board, score, progress);

        assertEquals(100, score.GetGameScore());
        for (BoardElement element : board[0]) {
            assertFalse(element.isBlock());
        }
    }

    @Test
    void findsAndClearsCompleteRowsAndAwardsLineScore() {
        int[] expectedScores = {0, 100, 300, 500, 800};

        for (int linesToClear = 1; linesToClear <= 4; linesToClear++) {
            BoardElement[][] board = new GameBoard(0).GetBoard();
            int firstClearedRow = GameBoard.boardRow - linesToClear;
            board[firstClearedRow - 1][0].setBlock(true);

            for (int row = firstClearedRow; row < GameBoard.boardRow; row++) {
                for (BoardElement element : board[row]) {
                    element.setBlock(true);
                }
            }

            GameProgress progress = new GameProgress();
            GameScore score = new GameScore(progress);
            int[] clearedRows = BlockDelete.FindDelLines(board);
            BlockDelete.DelCompleteLines(board, score, progress);

            for (int i = 0; i < linesToClear; i++) {
                assertEquals(firstClearedRow + i, clearedRows[i]);
            }
            for (int i = linesToClear; i < clearedRows.length; i++) {
                assertEquals(-1, clearedRows[i]);
            }
            assertEquals(expectedScores[linesToClear], score.GetGameScore());
            assertTrue(board[GameBoard.boardRow - 1][0].isBlock());
            for (int col = 1; col < GameBoard.boardCol; col++) {
                assertFalse(board[GameBoard.boardRow - 1][col].isBlock());
            }
        }
    }

    @Test
    void horizontalLineDeletionRemovesItsTargetRow() {
        GameBoard gameBoard = new GameBoard(0);
        BoardElement[][] board = gameBoard.GetBoard();
        board[9][0].setBlock(true);
        fillRow(board, 10);

        BlockDelete.DeleteHLine(board, 10);

        assertTrue(board[10][0].isBlock());
        assertFalse(board[10][1].isBlock());
        for (BoardElement element : board[0]) {
            assertFalse(element.isBlock());
        }
    }

    @Test
    void verticalLineItemDeletesItsTargetColumnOnly() {
        GameBoard gameBoard = new GameBoard(0);
        BoardElement[][] board = gameBoard.GetBoard();
        for (BoardElement[] row : board) {
            row[4].setBlock(true);
        }
        board[10][3].setBlock(true);

        GameProgress progress = new GameProgress();
        dropItem(gameBoard, ItemType.DEL_VLINE, 4, 10, new GameScore(progress), progress);

        for (BoardElement[] row : board) {
            assertFalse(row[4].isBlock());
        }
        assertTrue(board[10][3].isBlock());
    }

    @Test
    void verticalCompressorMovesBlocksDownIntoEmptyCells() {
        GameBoard gameBoard = new GameBoard(0);
        BoardElement[][] board = gameBoard.GetBoard();
        board[2][4].setBlock(true);
        board[5][4].setBlock(true);

        GameProgress progress = new GameProgress();
        dropItem(gameBoard, ItemType.DEL_VEMPTY, 4, 10, new GameScore(progress), progress);

        for (int row = GameBoard.boardRow - 4; row < GameBoard.boardRow; row++) {
            assertTrue(board[row][4].isBlock());
        }
        assertFalse(board[GameBoard.boardRow - 5][4].isBlock());
    }

    @Test
    void areaItemFillsNearbyEmptyCellsAndClearsCompletedRow() {
        GameBoard gameBoard = new GameBoard(0);
        BoardElement[][] board = gameBoard.GetBoard();
        for (int col : new int[] {0, 1, 2, 6, 7, 8, 9}) {
            board[10][col].setBlock(true);
        }
        board[9][0].setBlock(true);
        GameProgress progress = new GameProgress();
        GameScore score = new GameScore(progress);
        int[] clearedRows = gameBoard.GetClearedRows();

        dropItem(gameBoard, ItemType.DEL_AEMPTY, 4, 10, score, progress);

        assertEquals(10, clearedRows[0]);
        assertEquals(-1, clearedRows[1]);
        assertEquals(100, score.GetGameScore());
        assertTrue(board[10][0].isBlock());
        for (int col : new int[] {1, 2, 6, 7, 8, 9}) {
            assertFalse(board[10][col].isBlock());
        }
        for (int col : new int[] {3, 4, 5}) {
            assertTrue(board[10][col].isBlock());
        }
    }

    @Test
    void aroundEmptyDeletionUsesDotBlockColorForNewCells() {
        BoardElement[][] board = new GameBoard(0).GetBoard();
        board[10][4].setBlock(true);
        board[10][4].setElementColorType(ColorType.BlockI);

        BlockDelete.DeleteAroundEmpty(board, 4, 10);

        assertTrue(board[9][3].isBlock());
        assertEquals(ColorType.GRAY, board[9][3].getElementColorType());
        assertTrue(board[10][3].isBlock());
        assertEquals(ColorType.GRAY, board[10][3].getElementColorType());
        assertEquals(ColorType.BlockI, board[10][4].getElementColorType());
    }

    @Test
    void fourVerticalLineBlockClearsFourCellsWhileFallingAndFixesAtFloor() {
        GameBoard gameBoard = new GameBoard(0);
        BoardElement[][] board = gameBoard.GetBoard();
        int x = 3;
        int y = 0;
        for (int col = x - 1; col <= x + 4; col++) {
            board[y + 2][col].setBlock(true);
        }
        board[y + 1][x + 1].setBlock(true);

        BlockData itemData = new Block().GetWeightBlock();
        itemData.SetItem(true);
        itemData.SetItemType(ItemType.DEL_4VLINE);
        itemData.SetItemPos(new int[] {0, 0});
        itemData.SetX(x);
        itemData.SetY(y);
        GameProgress progress = new GameProgress();
        BlockQueue nextBlocks = new BlockQueue(0, progress, Difficulty.NORMAL, GameMode.NORMAL);
        CurrentBlock currentBlock = new CurrentBlock(
                itemData, nextBlocks, null, true, false, gameBoard, () -> {});
        GameScore score = new GameScore(progress);
        BlockMove movement = new BlockMove(currentBlock, score, progress);
    

        assertEquals(2, itemData.GetShape().length);
        assertEquals(4, itemData.GetShape()[0].length);
        assertTrue(itemData.GetShape()[0][1]);
        assertTrue(itemData.GetShape()[1][0]);

        movement.MoveDown();

        assertFalse(currentBlock.GetCanMoveH());
        for (int col = x; col < x + 4; col++) {
            assertFalse(board[y + 2][col].isBlock());
        }
        assertTrue(board[y + 2][x - 1].isBlock());
        assertTrue(board[y + 2][x + 4].isBlock());
        assertEquals(0, score.GetGameScore());

        board[y + 1][x + 1].setBlock(false);
        int floorY = GameBoard.boardRow - itemData.GetShape().length;
        while (itemData.GetY() < floorY) {
            movement.MoveDown();
        }
        assertEquals(floorY, itemData.GetY());
        assertFalse(currentBlock.GetCanMoveH());
        assertFalse(movement.IsNoBlock(0));
        movement.MoveDown();

        assertTrue(currentBlock.GetCanMoveH());
        assertTrue(board[floorY][x + 1].isBlock());
        assertTrue(board[floorY][x + 2].isBlock());
        assertFalse(board[floorY][x].isBlock());
        assertFalse(board[floorY][x + 3].isBlock());
        for (int col = x; col < x + 4; col++) {
            assertTrue(board[floorY + 1][col].isBlock());
        }
    }

    private static void fillRow(BoardElement[][] board, int row) {
        for (BoardElement element : board[row]) {
            element.setBlock(true);
        }
    }

    private static void dropItem(GameBoard gameBoard, ItemType type, int x, int y,
            GameScore score, GameProgress progress) {
        BoardElement[][] board = gameBoard.GetBoard();
        BlockData itemData = new BlockData(
                new boolean[][] {{true}},
                ColorType.GRAY, 0, x, y,
                true, type,
                new int[] {0, 0}, PatternType.NONE);
        BlockQueue nextBlocks = new BlockQueue(0, progress, Difficulty.NORMAL, GameMode.NORMAL);
        CurrentBlock currentBlock = new CurrentBlock(
                itemData, nextBlocks, null, true, false, gameBoard, () -> {});

        board[y + 1][x].setBlock(true);
        BlockMove[] movement = new BlockMove[1];
        movement[0] = new BlockMove(
                currentBlock, score, progress, () -> movement[0].FinishDeleteAfterEffect(board));
        movement[0].MoveDown();
    }
}
