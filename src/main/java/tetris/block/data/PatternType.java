package tetris.block.data;

// BlockData, BoardElement, 패턴 렌더러가 공통으로 사용하는 무늬 종류.
public enum PatternType {
    NONE,                 // 무늬 없음
    VERTICAL_STRIPES,     // I: 세로 줄무늬
    HORIZONTAL_STRIPES,   // J: 가로 줄무늬
    CIRCLE,               // L: 원 윤곽
    CHECKERBOARD,         // O: 체커보드
    DIAMOND,              // S: 다이아몬드 윤곽
    GRID,                 // T: 가로·세로 격자무늬
    DOTS                  // Z: 작은 점무늬
}
