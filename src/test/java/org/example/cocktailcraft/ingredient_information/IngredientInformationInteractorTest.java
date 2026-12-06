package org.example.cocktailcraft.ingredient_information;

import java.net.URI;
import java.time.Instant;
import java.util.Optional;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationInputData;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationInteractor;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationOutputBoundary;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationOutputData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;

class IngredientInformationInteractorTest {
    @Test
    void passesCatalogIdAndLanguageToGatewayAndPresentsArticleOnce() {
        final IngredientArticle article = new IngredientArticle("Citron", "Un agrume.",
                URI.create("https://fr.wikipedia.org/wiki/Citron"), "CC BY-SA 4.0",
                URI.create("https://creativecommons.org/licenses/by-sa/4.0/"), 42);
        final RecordingPresenter presenter = new RecordingPresenter();
        final IngredientInformationInteractor interactor = new IngredientInformationInteractor((id, language) -> {
            assertEquals("lemon", id);
            assertEquals("fr", language);
            return article;
        }, presenter);

        interactor.execute(new IngredientInformationInputData("lemon", "fr"));

        assertNotNull(presenter.result);
        assertSame(article, presenter.result.getArticle());
        assertNull(presenter.failure);
        assertEquals(1, presenter.calls);
    }

    @ParameterizedTest
    @EnumSource(Reason.class)
    void preservesTypedFailures(Reason reason) {
        final Instant retryAt = reason == Reason.RATE_LIMITED || reason == Reason.SERVICE_UNAVAILABLE
                ? Instant.parse("2026-12-06T12:00:15Z") : null;
        final IngredientInformationException failure = new IngredientInformationException(reason, retryAt);
        final RecordingPresenter presenter = new RecordingPresenter();
        final IngredientInformationInteractor interactor = new IngredientInformationInteractor((id, language) -> {
            throw failure;
        }, presenter);

        interactor.execute(new IngredientInformationInputData("mint", "en"));

        assertSame(failure, presenter.failure);
        assertEquals(reason, presenter.failure.getReason());
        assertEquals(Optional.ofNullable(retryAt), presenter.failure.getRetryAt());
        assertNull(presenter.result);
        assertEquals(1, presenter.calls);
    }

    @Test
    void rejectsMissingSelectionOrLanguageWithoutCallingGateway() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final IngredientInformationInteractor interactor = new IngredientInformationInteractor(
                (id, language) -> fail("Incomplete selections must not reach the gateway."), presenter);

        interactor.execute(null);
        assertEquals(Reason.UNSUPPORTED_INGREDIENT, presenter.failure.getReason());

        interactor.execute(new IngredientInformationInputData("  ", "en"));
        assertEquals(Reason.UNSUPPORTED_INGREDIENT, presenter.failure.getReason());

        interactor.execute(new IngredientInformationInputData("ginger", null));
        assertEquals(Reason.UNSUPPORTED_LANGUAGE, presenter.failure.getReason());
        assertNull(presenter.result);
        assertEquals(3, presenter.calls);
    }

    private static final class RecordingPresenter implements IngredientInformationOutputBoundary {
        private IngredientInformationOutputData result;
        private IngredientInformationException failure;
        private int calls;

        @Override
        public void prepareSuccessView(IngredientInformationOutputData outputData) {
            result = outputData;
            calls++;
        }

        @Override
        public void prepareFailView(IngredientInformationException error) {
            failure = error;
            calls++;
        }
    }
}
