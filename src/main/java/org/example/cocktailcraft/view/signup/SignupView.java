package org.example.cocktailcraft.view.signup;

import java.awt.Font;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import org.example.cocktailcraft.interface_adapter.signup.SignupController;
import org.example.cocktailcraft.interface_adapter.signup.SignupState;
import org.example.cocktailcraft.interface_adapter.signup.SignupViewModel;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.Theme;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;

public class SignupView extends JPanel {

    private final SignupViewModel signupViewModel;
    private final I18n i18n;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmationField = new JPasswordField(20);

    private final JLabel errorLabel = new JLabel(" ");
    private final JButton signupButton;
    private final JButton loginButton;

    private SignupController signupController;
    private Runnable signupSuccessAction = () -> { };
    private Runnable loginAction = () -> { };

    public SignupView(SignupViewModel signupViewModel) {
        this(signupViewModel, new I18n(Language.ENGLISH));
    }

    public SignupView(SignupViewModel signupViewModel, I18n i18n) {
        super(new GridBagLayout());

        this.signupViewModel = signupViewModel;
        this.i18n = i18n;

        JLabel titleLabel = new JLabel(i18n.text("account.signup.title"));
        JLabel usernameLabel = new JLabel(i18n.text("account.username"));
        JLabel passwordLabel = new JLabel(i18n.text("account.password"));
        JLabel confirmationLabel =
                new JLabel(i18n.text("account.password.confirmation"));

        usernameLabel.setLabelFor(usernameField);
        passwordLabel.setLabelFor(passwordField);
        confirmationLabel.setLabelFor(confirmationField);

        signupButton = new JButton(i18n.text("account.signup"));
        loginButton = new JButton(i18n.text("account.back.to.login"));

        signupButton.setEnabled(false);

        titleLabel.setFont(Theme.font(titleLabel, Font.BOLD, 22f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        Theme.stylePrimary(signupButton);
        Theme.styleLink(loginButton);
        errorLabel.setForeground(Theme.DANGER);
        setBackground(Theme.BACKGROUND);

        addControl(titleLabel, 0);
        addControl(usernameLabel, 1);
        addControl(usernameField, 2);
        addControl(passwordLabel, 3);
        addControl(passwordField, 4);
        addControl(confirmationLabel, 5);
        addControl(confirmationField, 6);
        addControl(errorLabel, 7);
        addControl(signupButton, 8);
        addControl(loginButton, 9);

        signupButton.addActionListener(event -> signup());
        confirmationField.addActionListener(event -> signup());

        loginButton.addActionListener(event -> {
            clearForm();
            loginAction.run();
        });

        signupViewModel.addListener(this::updateView);
    }

    private void addControl(Component component, int row) {
        GridBagConstraints constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        add(component, constraints);
    }

    private void signup() {
        if (signupController != null) {
            char[] password = passwordField.getPassword();
            char[] confirmation = confirmationField.getPassword();

            try {
                signupController.execute(
                        usernameField.getText(),
                        new String(password),
                        new String(confirmation)
                );
            } finally {
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');

                passwordField.setText("");
                confirmationField.setText("");
            }
        }
    }

    private void updateView() {
        SignupState state = signupViewModel.getState();

        if (state.isSignupSuccessful()) {
            clearForm();
            signupSuccessAction.run();
        } else {
            errorLabel.setText(i18n.message(state.getErrorMessage()));
        }
    }

    public void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        confirmationField.setText("");
        errorLabel.setText(" ");
    }

    public void setSignupController(SignupController signupController) {
        this.signupController = signupController;
        signupButton.setEnabled(signupController != null);
    }

    public void setSignupSuccessAction(Runnable signupSuccessAction) {
        this.signupSuccessAction = signupSuccessAction;
    }

    public void setLoginAction(Runnable loginAction) {
        this.loginAction = loginAction;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Theme.paintCardBehind(graphics, this, 32);
    }
}
