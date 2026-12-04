package interface_adapter.calogin.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.calogin.logged_in.LoggedInState;
import interface_adapter.calogin.logged_in.LoggedInViewModel;
import interface_adapter.calogin.signup.SignupViewModel;
import use_case.calogin.login.LoginOutputBoundary;
import use_case.calogin.login.LoginOutputData;

import java.util.function.Consumer;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final LoggedInViewModel loggedInViewModel;
    private final ViewManagerModel viewManagerModel;

    /** Optional: called with the username after a successful login. */
    private Consumer<String> loginSuccessHandler;

    public LoginPresenter(ViewManagerModel viewManagerModel,
                          LoggedInViewModel loggedInViewModel,
                          LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
    }

    /** If set, a successful login hands the username to this instead of showing the logged-in screen. */
    public void setLoginSuccessHandler(Consumer<String> loginSuccessHandler) {
        this.loginSuccessHandler = loginSuccessHandler;
    }

    @Override
    public void prepareSuccessView(LoginOutputData response) {
        // Update the loggedInViewModel's state
        final LoggedInState loggedInState = loggedInViewModel.getState();
        loggedInState.setUsername(response.getUsername());
        this.loggedInViewModel.notifyStateChanged();

        // Clear everything from the LoginViewModel's state
        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        // In the full game, hand off to whatever comes next (load or create character)
        if (loginSuccessHandler != null) {
            loginSuccessHandler.accept(response.getUsername());
            return;
        }

        // Otherwise (standalone login demo) switch to the logged in view
        this.viewManagerModel.setState(LoggedInViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }

    @Override
    public void switchToSignupView() {
        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}