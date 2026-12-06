package org.example.cocktailcraft.signup;

import org.example.cocktailcraft.data_access.CocktailJsonReader;
import org.example.cocktailcraft.data_access.InMemoryUserDataAccessObject;
import org.example.cocktailcraft.use_case.signup.SignupInputData;
import org.example.cocktailcraft.use_case.signup.SignupInteractor;
import org.example.cocktailcraft.use_case.signup.SignupOutputBoundary;
import org.example.cocktailcraft.use_case.signup.SignupOutputData;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class SignupInteractorTest {

    @Test
    void successTest() {
        InMemoryUserDataAccessObject userDAO =
                new InMemoryUserDataAccessObject(new CocktailJsonReader());

        SignupInputData inputData =
                new SignupInputData("alice", "password123", "password123");

        SignupOutputBoundary presenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData outputData) {
                assertEquals("alice", outputData.getUsername());
                assertTrue(userDAO.existsByName("alice"));
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Signup should succeed: " + errorMessage);
            }
        };

        SignupInteractor interactor = new SignupInteractor(userDAO, presenter);

        interactor.execute(inputData);

        assertTrue(userDAO.existsByName("alice"));
    }

    @Test
    void failedWriteDoesNotReportSuccessfulSignup() {
        final InMemoryUserDataAccessObject dao = new InMemoryUserDataAccessObject() {
            @Override
            public void createUser(String username, String password) {
                throw new UncheckedIOException(new IOException("synthetic write failure"));
            }
        };
        final List<String> failures = new ArrayList<>();
        final SignupOutputBoundary presenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData outputData) {
                fail("A failed write must not report success.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                failures.add(errorMessage);
            }
        };

        new SignupInteractor(dao, presenter).execute(new SignupInputData("alice", "test-password", "test-password"));

        assertEquals(List.of("Unable to save the account. Please try again."), failures);
    }
}
