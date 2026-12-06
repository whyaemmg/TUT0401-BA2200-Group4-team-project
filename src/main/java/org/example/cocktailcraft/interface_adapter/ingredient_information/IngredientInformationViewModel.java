package org.example.cocktailcraft.interface_adapter.ingredient_information;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;

/** Ingredient information state owned by the event-dispatch thread. */
public final class IngredientInformationViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private boolean busy;
    private boolean loading;
    private IngredientArticle article;
    private IngredientInformationException failure;

    public boolean isBusy() {
        return busy;
    }

    public boolean isLoading() {
        return loading;
    }

    public IngredientArticle getArticle() {
        return article;
    }

    public IngredientInformationException getFailure() {
        return failure;
    }

    public void addListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    void start() {
        busy = true;
        loading = true;
        article = null;
        failure = null;
        notifyChanged();
    }

    void invalidate() {
        loading = false;
        article = null;
        failure = null;
        notifyChanged();
    }

    void finish(IngredientArticle result, IngredientInformationException error) {
        busy = false;
        loading = false;
        article = result;
        failure = error;
        notifyChanged();
    }

    private void notifyChanged() {
        changes.firePropertyChange("ingredientInformation", null, null);
    }
}
