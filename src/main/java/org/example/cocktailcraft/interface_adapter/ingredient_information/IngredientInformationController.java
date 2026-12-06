package org.example.cocktailcraft.interface_adapter.ingredient_information;

import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.swing.SwingWorker;

import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationInputBoundary;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationInputData;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationOutputBoundary;

/** Runs at most one lookup at a time and publishes only the current result. */
public final class IngredientInformationController {
    private final Function<IngredientInformationOutputBoundary, IngredientInformationInputBoundary> useCaseFactory;
    private final Predicate<String> supportedIngredient;
    private final IngredientInformationViewModel viewModel;
    private long generation;

    public IngredientInformationController(
            Function<IngredientInformationOutputBoundary, IngredientInformationInputBoundary> useCaseFactory,
            Predicate<String> supportedIngredient, IngredientInformationViewModel viewModel) {
        this.useCaseFactory = useCaseFactory;
        this.supportedIngredient = supportedIngredient;
        this.viewModel = viewModel;
    }

    public boolean supportsIngredient(String ingredientId) {
        return supportedIngredient.test(ingredientId);
    }

    /** Starts a lookup from the event-dispatch thread. */
    public void request(String ingredientId, String languageCode) {
        if (viewModel.isBusy() || !supportsIngredient(ingredientId)) {
            return;
        }

        final long requestGeneration = generation;
        final IngredientInformationInputData input = new IngredientInformationInputData(ingredientId, languageCode);
        viewModel.start();
        new SwingWorker<IngredientInformationPresenter, Void>() {
            @Override
            protected IngredientInformationPresenter doInBackground() {
                final IngredientInformationPresenter presenter = new IngredientInformationPresenter();
                useCaseFactory.apply(presenter).execute(input);
                return presenter;
            }

            @Override
            protected void done() {
                if (requestGeneration != generation) {
                    viewModel.finish(null, null);
                    return;
                }
                try {
                    final IngredientInformationPresenter result = get();
                    viewModel.finish(result.getArticle(), result.getFailure());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    viewModel.finish(null, new IngredientInformationException(Reason.INTERRUPTED));
                } catch (ExecutionException exception) {
                    viewModel.finish(null, new IngredientInformationException(Reason.API_ERROR));
                }
            }
        }.execute();
    }

    /** Discards the visible result. The worker keeps its slot until it returns. */
    public void invalidate() {
        generation++;
        viewModel.invalidate();
    }
}
