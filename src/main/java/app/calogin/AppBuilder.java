package app.calogin;

import data_access.calogin.FileUserDataAccessObject;
import entity.calogin.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.calogin.logged_in.ChangePasswordController;
import interface_adapter.calogin.logged_in.ChangePasswordPresenter;
import interface_adapter.calogin.logged_in.LoggedInViewModel;
import interface_adapter.calogin.login.LoginController;
import interface_adapter.calogin.login.LoginPresenter;
import interface_adapter.calogin.login.LoginViewModel;
import interface_adapter.calogin.logout.LogoutController;
import interface_adapter.calogin.logout.LogoutPresenter;
import interface_adapter.calogin.signup.SignupController;
import interface_adapter.calogin.signup.SignupPresenter;
import interface_adapter.calogin.signup.SignupViewModel;
import use_case.calogin.change_password.ChangePasswordInputBoundary;
import use_case.calogin.change_password.ChangePasswordInteractor;
import use_case.calogin.change_password.ChangePasswordOutputBoundary;
import use_case.calogin.login.LoginInputBoundary;
import use_case.calogin.login.LoginInteractor;
import use_case.calogin.login.LoginOutputBoundary;
import use_case.calogin.logout.LogoutInputBoundary;
import use_case.calogin.logout.LogoutInteractor;
import use_case.calogin.logout.LogoutOutputBoundary;
import use_case.calogin.signup.SignupInputBoundary;
import use_case.calogin.signup.SignupInteractor;
import use_case.calogin.signup.SignupOutputBoundary;
import view.calogin.LoggedInView;
import view.calogin.LoginView;
import view.calogin.SignupView;
import view.ViewManager;

import java.util.function.Consumer;
import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // set which data access implementation to use, can be any
    // of the classes from the data_access package

    // DAO version using local file storage
    final FileUserDataAccessObject userDataAccessObject = new FileUserDataAccessObject("users.csv", userFactory);

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private LoggedInViewModel loggedInViewModel;
    private LoggedInView loggedInView;
    private LoginView loginView;
    private Consumer<String> loginSuccessHandler;
    private LogoutController logoutController;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        loggedInViewModel = new LoggedInViewModel();
        loggedInView = new LoggedInView(loggedInViewModel);
        cardPanel.add(loggedInView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary = new SignupPresenter(viewManagerModel,
                signupViewModel, loginViewModel);
        final SignupInputBoundary userSignupInteractor = new SignupInteractor(
                userDataAccessObject, signupOutputBoundary, userFactory);

        SignupController controller = new SignupController(userSignupInteractor);
        signupView.setSignupController(controller);
        return this;
    }

    /** Sets what happens after a successful login. Call this BEFORE addLoginUseCase(). */
    public AppBuilder setLoginSuccessHandler(Consumer<String> loginSuccessHandler) {
        this.loginSuccessHandler = loginSuccessHandler;
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginPresenter loginPresenter = new LoginPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel);
        loginPresenter.setLoginSuccessHandler(loginSuccessHandler);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                userDataAccessObject, loginPresenter);

        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    public AppBuilder addChangePasswordUseCase() {
        final ChangePasswordOutputBoundary changePasswordOutputBoundary = new ChangePasswordPresenter(loggedInViewModel);

        final ChangePasswordInputBoundary changePasswordInteractor =
                new ChangePasswordInteractor(userDataAccessObject, changePasswordOutputBoundary, userFactory);

        ChangePasswordController changePasswordController = new ChangePasswordController(changePasswordInteractor);
        loggedInView.setChangePasswordController(changePasswordController);
        return this;
    }

    /**
     * Adds the Logout Use Case to the application.
     * @return this builder
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary = new LogoutPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel);

        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

        logoutController = new LogoutController(logoutInteractor);
        loggedInView.setLogoutController(logoutController);
        return this;
    }

    /** Returns the application to the login screen through the normal logout flow. */
    public void returnToLogin() {
        if (logoutController != null) {
            logoutController.execute();
        } else {
            viewManagerModel.setState(interface_adapter.calogin.login.LoginViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        }
    }

    public JFrame build() {
        final JFrame application = new JFrame("User Login Example");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }


}
