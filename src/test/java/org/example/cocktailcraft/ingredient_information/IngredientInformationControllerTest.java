package org.example.cocktailcraft.ingredient_information;

import java.net.URI;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationController;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationViewModel;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationDataAccessInterface;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationInteractor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IngredientInformationControllerTest {
    @Test
    void invalidationDiscardsTheResultWhileKeepingTheWorkerSlot() throws Exception {
        final CountDownLatch started = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch finished = new CountDownLatch(1);
        final AtomicInteger calls = new AtomicInteger();
        final AtomicBoolean workerUsedEdt = new AtomicBoolean();
        final IngredientInformationViewModel model = new IngredientInformationViewModel();
        final IngredientInformationController controller = controller((id, language) -> {
            calls.incrementAndGet();
            workerUsedEdt.set(SwingUtilities.isEventDispatchThread());
            started.countDown();
            waitForGatewayRelease(release);
            return new IngredientArticle("Citron", "Un agrume.", URI.create("https://fr.wikipedia.org/wiki/Citron"),
                    "CC BY-SA 4.0", URI.create("https://creativecommons.org/licenses/by-sa/4.0/"), 42);
        }, model);

        try {
            SwingUtilities.invokeAndWait(() -> {
                model.addListener(event -> {
                    if (!model.isBusy()) {
                        finished.countDown();
                    }
                });
                controller.request("lemon", "fr");
                assertTrue(model.isLoading());
            });
            assertTrue(started.await(5, TimeUnit.SECONDS));
            SwingUtilities.invokeAndWait(() -> {
                controller.request("lemon", "fr");
                controller.invalidate();
                assertTrue(model.isBusy());
                assertFalse(model.isLoading());
                controller.request("lemon", "fr");
            });
        } finally {
            release.countDown();
        }

        assertTrue(finished.await(5, TimeUnit.SECONDS));
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(1, calls.get());
            assertFalse(workerUsedEdt.get());
            assertNull(model.getArticle());
            assertNull(model.getFailure());
        });
    }

    @Test
    void publishesTypedFailureAndRetryTimeOnTheEdt() throws Exception {
        final CountDownLatch finished = new CountDownLatch(1);
        final AtomicBoolean completionOnEdt = new AtomicBoolean();
        final IngredientInformationViewModel model = new IngredientInformationViewModel();
        final IngredientInformationException failure = new IngredientInformationException(
                Reason.RATE_LIMITED, Instant.parse("2026-12-07T12:00:00Z"));
        final IngredientInformationController controller = controller((id, language) -> {
            throw failure;
        }, model);

        SwingUtilities.invokeAndWait(() -> {
            model.addListener(event -> {
                if (!model.isBusy()) {
                    completionOnEdt.set(SwingUtilities.isEventDispatchThread());
                    finished.countDown();
                }
            });
            controller.request("lemon-juice", "fr");
            assertFalse(model.isBusy());
            controller.request("lemon", "fr");
        });

        assertTrue(finished.await(5, TimeUnit.SECONDS));
        SwingUtilities.invokeAndWait(() -> {
            assertTrue(completionOnEdt.get());
            assertSame(failure, model.getFailure());
            assertNull(model.getArticle());
        });
    }

    private static IngredientInformationController controller(IngredientInformationDataAccessInterface gateway,
                                                               IngredientInformationViewModel model) {
        return new IngredientInformationController(presenter -> new IngredientInformationInteractor(gateway, presenter),
                "lemon"::equals, model);
    }

    private static void waitForGatewayRelease(CountDownLatch release) throws IngredientInformationException {
        try {
            if (!release.await(10, TimeUnit.SECONDS)) {
                throw new IngredientInformationException(Reason.TIMEOUT);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IngredientInformationException(Reason.INTERRUPTED);
        }
    }
}
