package org.vaadin.application.layout;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.vaadin.application.databaseCommands;
import org.vaadin.application.views.AboutView;
import org.vaadin.application.views.CentreView;
import org.vaadin.application.views.ContactView;
import org.vaadin.application.views.DashboardView;
import org.vaadin.application.views.HomeView;
import org.vaadin.application.views.loginView;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.spring.security.AuthenticationContext;

@AnonymousAllowed 

public class MainLayout extends AppLayout implements BeforeEnterObserver{
    private Avatar avatar = new Avatar();
    private final databaseCommands dbCommands;

    private final Map<Button, Class<? extends Component>> navButtons = new HashMap<>();
    
    //login check setup
    private final AuthenticationContext authContext;

    public MainLayout(AuthenticationContext authContext, databaseCommands dbcommands) {
        this.authContext = authContext;
        this.dbCommands = dbcommands;
        createHeader();
        this.addClassName("main_layout");
    }

    private void createHeader() {
        Image logo = new Image("images/velorimlogo.webp", "Velorim Logo");

        // Links to other main pages (passing 2 arguments each)
        HorizontalLayout topNav = new HorizontalLayout(
            createNavButton("Home", HomeView.class), 
            createNavButton("Find your centre", CentreView.class),
            createNavButton("About us", AboutView.class),
            createNavButton("Contact us", ContactView.class),
            createNavButton("Dashboard", DashboardView.class)
        );
        
        
        // Layout positioning and spacing settings
        topNav.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        topNav.setSpacing(false); // Handled by CSS gap
        topNav.setAlignItems(FlexComponent.Alignment.CENTER);

        // Attach class for the dark pill capsule wrapper
        topNav.addClassName("segmented-pill-nav");

        // Place logo and menu side-by-side in header
        HorizontalLayout header = new HorizontalLayout(logo, topNav);
        header.setPadding(true);
        header.setSpacing(true);
        header.setVerticalComponentAlignment(FlexComponent.Alignment.CENTER, logo, topNav);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        
        // Gap between logo and topNav
        header.getStyle().set("gap", "5rem");
        header.getStyle().set("padding-left", "4.75rem");
            
        // Push menu items across top
        header.expand(topNav);

        //user login setion
        HorizontalLayout userSection = new HorizontalLayout();
        userSection.setAlignItems(FlexComponent.Alignment.START);
        userSection.addClassName("userArea");

        Avatar avatar = new Avatar();
        Button loginButton;
            if(authContext.isAuthenticated()){
                loginButton = new Button("Logout", e -> authContext.logout());

                //sets the avatar to show that they are logged in via displasying their username initial
                String username = authContext.getAuthenticatedUser(Object.class).map(principal -> {
                    if (principal instanceof UserDetails details) {
                        return details.getUsername();
                    }
                return principal.toString();
                
            }).orElse("");
                avatar = createUserAvatar(authContext, dbCommands.getAvatar(username));
            }
            else {
                loginButton = new Button("Login", e -> UI.getCurrent().navigate(loginView.class));
            }
        userSection.add(avatar, loginButton);

        // Add header bar to the navbar zone at the top
        addToNavbar(header, userSection);
    }

    private Button createNavButton(String text, Class<? extends Component> viewClass) {
        Button btn = new Button(text, e -> UI.getCurrent().navigate(viewClass));
        btn.addClassName("pill-item");

        // Checks active page target against viewClass to highlight correct button
        boolean isActive = UI.getCurrent().getActiveRouterTargetsChain().stream().anyMatch(target -> target.getClass().equals(viewClass));
        
        if (isActive) {
            btn.addClassName("active");
        }

        navButtons.put(btn, viewClass);

        return btn;
    }

    public void beforeEnter(BeforeEnterEvent event) {
        String rawPath = event.getLocation().getPath();
        
        // Use an effectively final variable for the path to satisfy Java's lambda rules
        final String currentPath = rawPath.isEmpty() ? "home" : rawPath;

        // Dynamically toggle the "active" class using a clean switch statement
        navButtons.forEach((btn, viewClass) -> {
            boolean isActive = false;

            switch (currentPath) {
                case "home": isActive = viewClass.equals(HomeView.class);
                    break;
                case "centre": isActive = viewClass.equals(CentreView.class);
                    break;
                case "about": isActive = viewClass.equals(AboutView.class);
                    break;
                case "contact": isActive = viewClass.equals(ContactView.class);
                    break;
                case "dashboard": isActive = viewClass.equals(DashboardView.class);
                    break;
                default:
                    isActive = false;
                    break;
            }

            if (isActive) {
                btn.addClassName("active");
            } else {
                btn.removeClassName("active");
            }
        });
    }

    private static Optional<String> getAuthenticatedUsername(AuthenticationContext authContext) {
        return Optional.ofNullable(authContext).flatMap(ctx -> ctx.getAuthenticatedUser(Object.class)).map(principal -> {
            if (principal instanceof UserDetails details) {
                return details.getUsername();
            }
            return principal.toString();
        });
    }
    
    //Helper methods used for profile view
    public static Avatar createUserAvatar(AuthenticationContext authContext, String url) {
        Avatar avatar = new Avatar();

        if (authContext.isAuthenticated()) {
            if (url == null || url.isBlank()) {
                getAuthenticatedUsername(authContext).ifPresent(name -> avatar.setName(name));
            } else {
                avatar.setImage(url);
            }
        }
        return avatar;
    }

    public static Avatar createUserAvatarLARGE(AuthenticationContext authContext, String url) {
        Avatar avatar = new Avatar();
        avatar.setWidth("100px");
        avatar.setHeight("100px");

        if (authContext.isAuthenticated()) {
            if (url == null || url.isBlank()) {
                getAuthenticatedUsername(authContext).ifPresent(name -> avatar.setName(name));
            } else {
                avatar.setImage(url);
            }
        }
        return avatar;
    }

    public void updateUserAvatar(String url) {
        if (authContext.isAuthenticated()) {
            if (url == null || url.isBlank()) {
                this.avatar.setImage((String) null);
                getAuthenticatedUsername(authContext).ifPresent(name -> this.avatar.setName(name));
            } else {
                this.avatar.setImage(url);
            }
        }
    }
}