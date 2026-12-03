package org.example.cocktailcraft.interface_adapter.view_custom_recipe;

import java.util.ArrayList;
import java.util.List;

public class ViewCustomRecipeViewModel {

    private ViewCustomRecipeState state =
            new ViewCustomRecipeState();

    private final List<ViewCustomRecipeViewModelListener> listeners =
            new ArrayList<>();

    public ViewCustomRecipeState getState() {
        return state;
    }

    public void setState(ViewCustomRecipeState state) {
        this.state = state;
    }

    public void addListener(
            ViewCustomRecipeViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (ViewCustomRecipeViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void clearState() {
        state = new ViewCustomRecipeState();
        notifyStateChanged();
    }
}
