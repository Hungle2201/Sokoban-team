import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class TestA {
    private static final String MAP_NGAN = "#####\n#@$.#\n#####\n";
    private static final String MAP_PHONG = "######\n#    #\n# @  #\n#  $.#\n######\n";
    private static final String MAP_HANH_LANG = "#######\n#@$  .#\n#######\n";

    private static int passed = 0;
    private static int failed = 0;

    private static Game loadGame(String map) {
        try (LevelLector lector = new LevelLector(
                new ByteArrayInputStream(map.getBytes(StandardCharsets.UTF_8)))) {
            return new Game(lector);
        }
    }

    private static void check(boolean condition, String message) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + message);
        }
    }

    private static void testDiVaoTuong() {
        Game game = loadGame(MAP_NGAN);
        check(game.move(0, -1) == Game.Move.BLOCKED, "testDiVaoTuong: phai BLOCKED");
        check(game.playerL() == 1 && game.playerC() == 1, "testDiVaoTuong: dung yen (1,1)");
        check(game.steps() == 0, "testDiVaoTuong: steps == 0");
    }

    private static void testDiBinhThuong() {
        Game game = loadGame(MAP_PHONG);
        check(game.move(0, 1) == Game.Move.WALKED, "testDiBinhThuong: phai WALKED");
        check(game.playerL() == 2 && game.playerC() == 3, "testDiBinhThuong: sang (2,3)");
        check(!game.level().hasPlayer(2, 2), "testDiBinhThuong: xoa (2,2)");
        check(game.steps() == 1 && game.pushes() == 0, "testDiBinhThuong: 1 buoc, 0 day");
    }

    private static void testDayThung() {
        Game game = loadGame(MAP_HANH_LANG);
        check(game.move(0, 1) == Game.Move.PUSHED, "testDayThung: phai PUSHED");
        check(game.level().hasBox(1, 3), "testDayThung: thung sang (1,3)");
        check(game.playerL() == 1 && game.playerC() == 2, "testDayThung: nguoi sang (1,2)");
        check(game.pushes() == 1, "testDayThung: 1 day");
    }

    private static void testDayThungVaoTuong() {
        Game game = loadGame("#####\n#.@$#\n#####\n");
        check(game.move(0, 1) == Game.Move.BLOCKED, "testDayThungVaoTuong: phai BLOCKED");
        check(game.level().hasBox(1, 3), "testDayThungVaoTuong: thung dung yen");
        check(game.playerL() == 1 && game.playerC() == 2, "testDayThungVaoTuong: nguoi dung yen");
        check(game.steps() == 0 && game.pushes() == 0, "testDayThungVaoTuong: 0 buoc, 0 day");
    }

    private static void testDayHaiThung() {
        Game game = loadGame("#######\n#@$$..#\n#######\n");
        check(game.move(0, 1) == Game.Move.BLOCKED, "testDayHaiThung: phai BLOCKED");
        check(game.level().hasBox(1, 2) && game.level().hasBox(1, 3), "testDayHaiThung: 2 thung dung yen");
        check(game.playerL() == 1 && game.playerC() == 1, "testDayHaiThung: nguoi dung yen");
    }

    private static void testThangMan() {
        Game game = loadGame(MAP_NGAN);
        check(!game.level().isFinished(), "testThangMan: ban dau chua thang");
        check(game.move(0, 1) == Game.Move.WON, "testThangMan: phai WON");
        check(game.level().isFinished(), "testThangMan: isFinished() == true");
    }

    private static void testDiSauKhiThang() {
        Game game = loadGame(MAP_NGAN);
        game.move(0, 1);
        check(game.move(0, -1) == Game.Move.BLOCKED, "testDiSauKhiThang: phai BLOCKED");
        check(game.steps() == 1, "testDiSauKhiThang: steps giu nguyen 1");
    }

    private static void testUndoBuocDi() {
        Game game = loadGame(MAP_PHONG);
        game.move(0, 1);
        check(game.undo(), "testUndoBuocDi: undo tra ve true");
        check(game.playerL() == 2 && game.playerC() == 2, "testUndoBuocDi: ve (2,2)");
        check(!game.level().hasPlayer(2, 3), "testUndoBuocDi: xoa (2,3)");
        check(game.steps() == 0, "testUndoBuocDi: 0 buoc");
    }

    private static void testUndoBuocDay() {
        Game game = loadGame(MAP_HANH_LANG);
        game.move(0, 1);
        check(game.undo(), "testUndoBuocDay: undo tra ve true");
        check(game.level().hasBox(1, 2) && !game.level().hasBox(1, 3), "testUndoBuocDay: thung ve (1,2)");
        check(game.playerL() == 1 && game.playerC() == 1, "testUndoBuocDay: nguoi ve (1,1)");
        check(game.steps() == 0 && game.pushes() == 0, "testUndoBuocDay: 0 buoc, 0 day");
    }

    private static void testUndoSauKhiThang() {
        Game game = loadGame(MAP_NGAN);
        game.move(0, 1);
        game.undo();
        check(!game.level().isFinished(), "testUndoSauKhiThang: sau undo het thang");
        check(game.move(0, 1) == Game.Move.WON, "testUndoSauKhiThang: day lai WON");
    }

    private static void testUndoKhiChuaDi() {
        Game game = loadGame(MAP_PHONG);
        check(!game.undo(), "testUndoKhiChuaDi: undo tra ve false");
        check(game.playerL() == 2 && game.playerC() == 2, "testUndoKhiChuaDi: giu nguyen (2,2)");
    }

    private static void testLichSuDeSave() {
        Game game = loadGame(MAP_PHONG);
        game.move(0, 1);
        game.move(-1, 0);
        game.move(0, -1);
        check("RUL".equals(game.moveHistory()), "testLichSuDeSave: moveHistory == RUL");
        game.undo();
        check("RU".equals(game.moveHistory()), "testLichSuDeSave: sau undo con RU");
    }

    public static void main(String[] args) {
        testDiVaoTuong();
        testDiBinhThuong();
        testDayThung();
        testDayThungVaoTuong();
        testDayHaiThung();
        testThangMan();
        testDiSauKhiThang();
        testUndoBuocDi();
        testUndoBuocDay();
        testUndoSauKhiThang();
        testUndoKhiChuaDi();
        testLichSuDeSave();

        System.out.println(passed + " dat, " + failed + " loi");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
