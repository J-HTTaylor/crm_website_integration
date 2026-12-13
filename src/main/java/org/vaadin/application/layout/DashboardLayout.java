package org.vaadin.application.layout;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.vaadin.application.databaseCommands;
import org.vaadin.application.views.*;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;

import jakarta.annotation.security.PermitAll;

@PermitAll
public class DashboardLayout extends AppLayout implements BeforeEnterObserver {

    private final Map<Button, Class<? extends Component>> navButtons = new HashMap<>();
    private final AuthenticationContext authContext;
    private final databaseCommands dbCommands;
    private final Div viewContainer = new Div();
    private Avatar avatar = new Avatar();

    public DashboardLayout(AuthenticationContext authContext, databaseCommands dbcommands) {
        this.authContext = authContext;
        this.dbCommands = dbcommands;

        // Page alignment direction
        getElement().setAttribute("dir", "ltr");
        createHeader();
        createDrawer();
        createFooterWrapper();
        this.addClassName("dashboard_layout");
    }

    private void createHeader() {
        Image logo = new Image("images/velorimlogo.webp", "Velorim Logo");

        HorizontalLayout topNav = new HorizontalLayout(
            createNavButton("Home", HomeView.class),
            createNavButton("Find your centre", CentreView.class),
            createNavButton("About us", AboutView.class),
            createNavButton("Contact us", ContactView.class),
            createNavButton("Dashboard", DashboardView.class)
        );

        // Set button location
        topNav.getStyle().set("margin-left", "70px");
        topNav.setJustifyContentMode(FlexComponent.JustifyContentMode.START);
        topNav.setSpacing(false);
        topNav.setAlignItems(FlexComponent.Alignment.CENTER);

        // Add your pill wrapper class if you use one here too
        topNav.addClassName("segmented-pill-nav");

        // Includes the DrawerToggle button next to the logo
        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, topNav);
        header.setPadding(true);
        header.setSpacing(true);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.setVerticalComponentAlignment(FlexComponent.Alignment.CENTER, logo, topNav);

        header.expand(topNav);

        //user login setion
        HorizontalLayout userSection = new HorizontalLayout();
        userSection.setAlignItems(FlexComponent.Alignment.START);
        userSection.addClassName("userArea");

        Button loginButton;
            if (authContext.isAuthenticated()) {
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

    private void createFooterWrapper() {
        Footer footer = new Footer();
        footer.addClassName("app-footer");
        footer.getStyle()
                .set("margin-top", "auto")
                .set("width", "100%")
                .set("box-sizing", "border-box")
                .set("padding", "1.25rem 2rem")
                .set("color", "var(--lumo-body-text)");

        Span copy = new Span("© 2026 Velorim. All rights reserved.");
        HorizontalLayout links = new HorizontalLayout(
                new RouterLink("Home", HomeView.class),
                new RouterLink("Find your centre", CentreView.class),
                new RouterLink("About us", AboutView.class),
                new RouterLink("Contact us", ContactView.class),
                new RouterLink("Dashboard", DashboardView.class)
        );
        links.setSpacing(true);

        HorizontalLayout bar = new HorizontalLayout(copy, links);
        bar.setWidthFull();
        bar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        bar.setAlignItems(FlexComponent.Alignment.CENTER);

        footer.add(bar);

        VerticalLayout pageShell = new VerticalLayout(viewContainer, footer);
        pageShell.setSizeFull();
        pageShell.setPadding(false);
        pageShell.setSpacing(false);
        viewContainer.getStyle()
                .set("flex", "1 0 auto")
                .set("width", "100%")
                .set("box-sizing", "border-box");

        super.setContent(pageShell);
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        viewContainer.removeAll();
        if (content != null) {
            viewContainer.getElement().appendChild(content.getElement());
        }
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

    private void createDrawer() {
        SideNav nav = new SideNav();
        nav.setWidthFull();

        SideNavItem overview = new SideNavItem("Overview", DashboardView.class, VaadinIcon.HOME.create());
        SideNavItem locations = new SideNavItem("Locations", LocationsView.class, VaadinIcon.MAP_MARKER.create());
        SideNavItem products = new SideNavItem("Products", ProductsView.class, VaadinIcon.TAGS.create());
        SideNavItem collections = new SideNavItem("Deliveries & collections", CollectionsView.class, VaadinIcon.TRUCK.create());
        SideNavItem profile = new SideNavItem("Profile", ProfileView.class, VaadinIcon.USERS.create());

        nav.addItem(overview, locations, products, collections, profile);
        addToDrawer(nav);
    }

    public void beforeEnter(BeforeEnterEvent event) {
        Class<?> targetView = event.getNavigationTarget();

        navButtons.forEach((btn, viewClass) -> {
            boolean isActive = false;

            // 1. Normal behavior for public pages (Home, Centre, About, Contact)
            if (viewClass.equals(targetView)) {
                isActive = true;
            }
            // 2. HARD SET: If the user is on ANY dashboard sub-page, always light up the Dashboard button
            else if (btn.getText().equals("Dashboard") && (
                    targetView.equals(DashboardView.class) ||
                    targetView.equals(LocationsView.class) ||
                    targetView.equals(ProductsView.class) ||
                    targetView.equals(CollectionsView.class) ||
                    targetView.equals(ProfileView.class))) {
                isActive = true;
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