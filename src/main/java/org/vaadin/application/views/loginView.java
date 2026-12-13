package org.vaadin.application.views;

import org.vaadin.application.layout.MainLayout;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.login.LoginOverlay;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@PageTitle("Login")
@Route(value = "login", layout = MainLayout.class)
@AnonymousAllowed 

public class loginView extends VerticalLayout implements BeforeEnterObserver {

    public final LoginOverlay loginOverlay = new LoginOverlay();

    public loginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        Button exit = new Button("X", e -> getUI().ifPresent(ui -> ui.navigate("")));
        exit.addThemeVariants(ButtonVariant.SMALL);

        Image logo = new Image("images/velorimlogo.webp", "Velorim Logo");
        
        VerticalLayout titleArea = new VerticalLayout(exit, logo);
        titleArea.setPadding(false);
        titleArea.setSpacing(false);
        titleArea.setWidthFull();
        titleArea.setHorizontalComponentAlignment(Alignment.END, exit);
        titleArea.setHorizontalComponentAlignment(Alignment.CENTER, logo);

        //LoginOverlay loginOverlay = new LoginOverlay();
        add(loginOverlay);
        loginOverlay.setOpened(false);
        loginOverlay.getElement().setAttribute("no-autofocus", "");
        
        
        loginOverlay.setAction("login");
        loginOverlay.setTitle(titleArea);
        loginOverlay.setDescription("Sign in to your account");
        loginOverlay.setOpened(true);
        loginOverlay.setForgotPasswordButtonVisible(false);
    }

    public void beforeEnter(BeforeEnterEvent event) {
        boolean hasLoginError = event.getLocation()
            .getQueryParameters()
            .getParameters()
            .containsKey("error");

        if (hasLoginError) {
            loginOverlay.setError(true);
            loginOverlay.setOpened(true);
        }
    }
}
