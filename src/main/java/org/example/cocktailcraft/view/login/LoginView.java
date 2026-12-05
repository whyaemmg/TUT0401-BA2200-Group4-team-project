package org.example.cocktailcraft.view.login;

import java.awt.Font;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import org.example.cocktailcraft.interface_adapter.login.LoginController;
import org.example.cocktailcraft.interface_adapter.login.LoginState;
import org.example.cocktailcraft.interface_adapter.login.LoginViewModel;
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

public class LoginView extends JPanel {

    private final LoginViewModel loginViewModel;
    private final I18n i18n;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    private final JLabel errorLabel = new JLabel(" ");
    private final JButton loginButton;
    private final JButton signupButton;

    private LoginController loginController;
    private Runnable loginSuccessAction = () -> { };
    private Runnable signupAction = () -> { };

    public LoginView(LoginViewModel loginViewModel) {
        this(loginViewModel, new I18n(Language.ENGLISH));
    }

    public LoginView(LoginViewModel loginViewModel, I18n i18n) {
        super(new GridBagLayout());

        this.loginViewModel = loginViewModel;
        this.i18n = i18n;

        JLabel titleLabel = new JLabel(i18n.text("account.login.title"));
        JLabel usernameLabel = new JLabel(i18n.text("account.username"));
        JLabel passwordLabel = new JLabel(i18n.text("account.password"));

        usernameLabel.setLabelFor(usernameField);
        passwordLabel.setLabelFor(passwordField);

        loginButton = new JButton(i18n.text("account.login"));
        signupButton = new JButton(i18n.text("account.create"));

        loginButton.setEnabled(false);

        titleLabel.setFont(Theme.font(titleLabel, Font.BOLD, 22f));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        Theme.stylePrimary(loginButton);
        Theme.styleLink(signupButton);
        errorLabel.setForeground(Theme.DANGER);
        setBackground(Theme.BACKGROUND);

        addControl(titleLabel, 0);
        addControl(usernameLabel, 1);
        addControl(usernameField, 2);
        addControl(passwordLabel, 3);
        addControl(passwordField, 4);
        addControl(errorLabel, 5);
        addControl(loginButton, 6);
        addControl(signupButton, 7);

        loginButton.addActionListener(event -> login());
        passwordField.addActionListener(event -> login());

        signupButton.addActionListener(event -> {
            clearForm();
            signupAction.run();
        });

        loginViewModel.addListener(this::updateView);
    }

    private void addControl(Component component, int row) {
        GridBagConstraints constraints = new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.insets = new Insets(4, 4, 4, 4);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        add(component, constraints);
    }

    private void login() {
        if (loginController != null) {
            char[] password = passwordField.getPassword();

            try {
                loginController.execute(
                        usernameField.getText(),
                        new String(password)
                );
            } finally {
                Arrays.fill(password, '\0');
                passwordField.setText("");
            }
        }
    }

    private void updateView() {
        LoginState state = loginViewModel.getState();

        if (state.isLoginSuccessful()) {
            clearForm();
            loginSuccessAction.run();
        } else {
            errorLabel.setText(i18n.message(state.getErrorMessage()));
        }
    }

    public void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
        loginButton.setEnabled(loginController != null);
    }

    public void setLoginSuccessAction(Runnable loginSuccessAction) {
        this.loginSuccessAction = loginSuccessAction;
    }

    public void setSignupAction(Runnable signupAction) {
        this.signupAction = signupAction;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Theme.paintCardBehind(graphics, this, 32);
    }
}
