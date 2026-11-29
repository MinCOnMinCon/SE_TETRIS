package tetris.onlinemulti.lobby;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import tetris.onlinemulti.lobby.OnlineLobbyScreen.Role;
import tetris.settings.GameSettings.GameMode;

class OnlineLobbyReadyToggleTest {
    @BeforeAll
    static void initializeJavaFx() throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        Runnable initialize = () -> {
            Platform.setImplicitExit(false);
            ready.countDown();
        };
        try {
            Platform.startup(initialize);
        } catch (IllegalStateException alreadyStarted) {
            Platform.runLater(initialize);
        }
        assertTrue(ready.await(10, TimeUnit.SECONDS), "JavaFX 초기화 시간 초과");
    }

    @Test
    void clientReadyAndUnreadyUpdateServerLobby() throws Exception {
        OnlineLobbyScreen[] screens = new OnlineLobbyScreen[2];
        OnlineLobbyServer[] servers = new OnlineLobbyServer[1];
        runOnFxThread(() -> {
            screens[0] = new OnlineLobbyScreen(Role.SERVER, GameMode.NORMAL, () -> {});
            screens[1] = new OnlineLobbyScreen(Role.CLIENT, GameMode.NORMAL, () -> {});
            servers[0] = new OnlineLobbyServer(screens[0], 0);
            try {
                servers[0].start();
            } catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
        });

        OnlineLobbyClient client = new OnlineLobbyClient("127.0.0.1", servers[0].getPort(), screens[1]);
        try {
            client.connect();
            assertTrue(waitUntil(() -> {
                try {
                    return readOnFx(() -> "준비중".equals(screens[0].getClientStatusText()));
                } catch (Exception exception) {
                    return false;
                }
            }));

            client.sendReady();
            assertTrue(waitUntil(() -> {
                try {
                    return readOnFx(() -> "준비완료".equals(screens[0].getClientStatusText())
                            && !screens[0].getActionButton().isDisabled());
                } catch (Exception exception) {
                    return false;
                }
            }));

            client.sendUnready();
            assertTrue(waitUntil(() -> {
                try {
                    return readOnFx(() -> "준비중".equals(screens[0].getClientStatusText())
                            && screens[0].getActionButton().isDisabled());
                } catch (Exception exception) {
                    return false;
                }
            }));

            runOnFxThread(() -> {
                screens[1].setClientReady(true);
                assertEquals("준비 취소", screens[1].getActionButton().getText());
                screens[1].setClientReady(false);
                assertEquals("준비하기", screens[1].getActionButton().getText());
            });
        } finally {
            client.close();
            servers[0].close();
        }
    }

    private static boolean waitUntil(java.util.function.BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean()) {
                return true;
            }
            Thread.sleep(50);
        }
        return false;
    }

    private static boolean readOnFx(java.util.function.BooleanSupplier supplier) throws Exception {
        FutureTask<Boolean> task = new FutureTask<>(supplier::getAsBoolean);
        Platform.runLater(task);
        return task.get(2, TimeUnit.SECONDS);
    }

    private static void runOnFxThread(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(10, TimeUnit.SECONDS);
    }
}
