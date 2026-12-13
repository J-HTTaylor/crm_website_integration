package org.vaadin.application;

import com.vaadin.browserless.SpringBrowserlessTest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.login.LoginOverlay;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.router.QueryParameters;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.vaadin.application.views.*;

@SpringBootTest
class pageTests extends SpringBrowserlessTest {

    //test that the pages are there and any user  can view
    @Test
    @WithAnonymousUser
    void publicPagesExist() {
        assertNotNull(navigate(HomeView.class));
        assertNotNull(navigate(CentreView.class));
        assertNotNull(navigate(AboutView.class));
        assertNotNull(navigate(ContactView.class));
        assertNotNull(navigate(loginView.class));
    }

    //test anon user redirect

    @Test
    @WithAnonymousUser
    void protectedPagesBlockAnonymousAccess() {
        assertRedirectedToLogin(DashboardView.class);
        assertRedirectedToLogin(ProfileView.class);
        assertRedirectedToLogin(CollectionsView.class);
        assertRedirectedToLogin(LocationsView.class);
        assertRedirectedToLogin(ProductsView.class);
    }

    
    //test signed in uer cna see all
    @Test
    @WithMockUser(username = "Admin", roles = {"USER"})
    void allPagesAccessibleWhenAuthenticated() {
        assertNotNull(navigate(HomeView.class));
        assertNotNull(navigate(CentreView.class));
        assertNotNull(navigate(AboutView.class));
        assertNotNull(navigate(ContactView.class));
        assertNotNull(navigate(loginView.class));

        //user only pages
        assertNotNull(navigate(DashboardView.class));
        assertNotNull(navigate(ProfileView.class));
        assertNotNull(navigate(CollectionsView.class));
        assertNotNull(navigate(LocationsView.class));
        assertNotNull(navigate(ProductsView.class));
    }

    // AboutView

    @Test
    @WithAnonymousUser
    @SuppressWarnings("unchecked")
    void aboutViewTest() {
        AboutView view = navigate(AboutView.class);
        assertNotNull(view);

        //tests the find a centre area
        Select<String> select = find(Select.class).withLabel("What would you like to recycle?").single();
        assertTrue(test(select).isUsable());
        assertEquals("All Materials", select.getValue());
        assertTrue(select.getListDataView().getItems().toList().containsAll(List.of("All Materials", "Li-ion Batteries ", "Tubes", "Tyres")));
        test(select).selectItem("Tyres");
        assertEquals("Tyres", select.getValue());

        //test distance options
        Select<String> distance = find(Select.class).withValue("5 Miles").single();
        assertTrue(test(distance).isUsable());
        assertEquals("5 Miles", distance.getValue());
        assertTrue(distance.getListDataView().getItems().toList().containsAll(List.of("5 Miles", "15 Miles","All")));
        test(distance).selectItem("All");
        assertEquals("All", distance.getValue());

        //test postcode field
        TextField postcodeField = find(TextField.class).withPlaceholder("Enter your postcode").single();
        assertTrue(test(postcodeField).isUsable());
        test(postcodeField).setValue("SW1A 1AA");
        assertEquals("SW1A 1AA", postcodeField.getValue());

        //tests contact button
        Button contactButton = find(Button.class).withText("Contact us").single();
        assertTrue(test(contactButton).isUsable());
        test(contactButton).click();

        //test button redirection
        assertEquals(ContactView.class, getCurrentView().getClass());
        String routePath = UI.getCurrent().getInternals().getActiveViewLocation().getPath();
        assertNotNull(routePath);
        assertFalse(routePath.isBlank());
    }

    // CentreView

    @SuppressWarnings("unchecked")
    @Test
    @WithAnonymousUser
    void centreViewTest() {
        CentreView view = navigate(CentreView.class);
        assertNotNull(view);
        
        //tests the find a centre area
        Select<String> select = find(Select.class).withLabel("What would you like to recycle?").single();
        assertTrue(test(select).isUsable());
        assertEquals("All Materials", select.getValue());
        assertTrue(select.getListDataView().getItems().toList().containsAll(List.of("All Materials", "Li-ion Batteries ", "Tubes", "Tyres")));
        test(select).selectItem("Tyres");
        assertEquals("Tyres", select.getValue());

        //test distance options
        Select<String> distance = find(Select.class).withValue("5 Miles").single();
        assertTrue(test(distance).isUsable());
        assertEquals("5 Miles", distance.getValue());
        assertTrue(distance.getListDataView().getItems().toList().containsAll(List.of("5 Miles", "15 Miles","All")));
        test(distance).selectItem("All");
        assertEquals("All", distance.getValue());

        //test postcode field
        TextField postcodeField = find(TextField.class).withPlaceholder("Enter your postcode").single();
        assertTrue(test(postcodeField).isUsable());
        test(postcodeField).setValue("SW1A 1AA");
        assertEquals("SW1A 1AA", postcodeField.getValue());

        //tests find button with invalid
        Button findButton = find(Button.class).withText("find your center").single();
        assertTrue(test(findButton).isUsable());
        
        test(postcodeField).setValue("123");
        test(findButton).click();
        assertTrue(find(H2.class).withText("Velorim").exists());

        //tests fiund with valid
        
        test(postcodeField).setValue("ws121lq");
        test(select).selectItem("All Materials");
        test(findButton).click();
        assertTrue(find(H2.class).withText("Boulevard Bikes").exists());

        //back and forward button check
        Button directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-forward") || iconAttr.endsWith(":arrow-forward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();
        assertTrue(find(H2.class).withText("Spoke & Pedal").exists());

        directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-backward") || iconAttr.endsWith(":arrow-backward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();
        test(directionButton).click();
        assertTrue(find(H2.class).withText("Sierra Cycle Co.").exists());

        //Map button check

        Button mapCheck = find(Button.class).withText("View on maps").single();
        assertTrue(test(mapCheck).isUsable());
        test(mapCheck).click();

    }

    // CollectionsView

    @SuppressWarnings({ "unchecked", "null" })
    @Test
    @WithMockUser(username = "Admin", roles = {"USER"})
    void collectionsViewTest() {
        CollectionsView view = navigate(CollectionsView.class);
        assertNotNull(view);

        //checks that the grid exists
        Grid<String[]> grid = find(Grid.class).single();
        assertTrue(test(grid).isUsable());

        List<String> headers = grid.getColumns().stream().map(Grid.Column::getHeaderText).toList();
        assertEquals(List.of("Product", "Location", "Due Date", "Status", "Service"), headers);

        //checks that the search fields are usable
        TextField productSearch = find(TextField.class).withPlaceholder("Product").single();
        TextField locationSearch = find(TextField.class).withPlaceholder("Location").single();
        TextField dueSearch = find(TextField.class).withPlaceholder("Due Date").single();
        TextField statusSearch = find(TextField.class).withPlaceholder("Status").single();
        TextField serviceSearch = find(TextField.class).withPlaceholder("Service").single();

        assertTrue(test(productSearch).isUsable());
        assertTrue(test(locationSearch).isUsable());
        assertTrue(test(dueSearch).isUsable());
        assertTrue(test(statusSearch).isUsable());
        assertTrue(test(serviceSearch).isUsable());

        //search field tests
        TextField[] testArray = new TextField[] {productSearch, locationSearch, dueSearch, statusSearch, serviceSearch};
        String[] terms = new String[] {"tyres", "spoke", "2024", "completed", "DHL"};
        for(int i = 0; i < testArray.length ; i++){
            final int colIndex = i;
            test(testArray[i]).setValue(terms[i]);
            List<String[]> filteredRows = grid.getListDataView().getItems().toList();
            assertTrue(filteredRows.stream().allMatch(r -> r[colIndex] != null && r[colIndex].toLowerCase().contains(terms[colIndex])));
            test(testArray[i]).setValue("");
        }

        //page option tests

        Button directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-forward") || iconAttr.endsWith(":arrow-forward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();

        directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-backward") || iconAttr.endsWith(":arrow-backward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();

        Select<Integer> select = (Select<Integer>) find(Select.class).withLabel("Items").single();
        assertTrue(test(select).isUsable());
        assertEquals(50, select.getValue());
        assertTrue(select.getListDataView().getItems().toList().containsAll(List.of(5, 10, 25, 50, 100)));

        select.setValue(25);
        assertEquals(25, select.getValue());
    }

    // ContactView

    @Test
    @WithAnonymousUser
    @SuppressWarnings("unchecked")
    void contactViewTest() {
        ContactView view = navigate(ContactView.class);
        assertNotNull(view);
        
        //Radio buttons

        RadioButtonGroup<String> contactType = find(RadioButtonGroup.class).single();
        assertTrue(test(contactType).isUsable());

        List<String> expectedItems = List.of("Make a Comment", "Nominate Your Local Bike shop", "Become a Centre");
        List<String> actualItems = contactType.getListDataView().getItems().toList();
        assertEquals(expectedItems, actualItems);
        assertEquals("Make a Comment", contactType.getValue());

        test(contactType).selectItem("Become a Centre");
        assertEquals("Become a Centre", contactType.getValue());

        // form choices
        TextField firstName = find(TextField.class).withLabel("First name").single();
        TextField lastName = find(TextField.class).withLabel("Last name").single();
        EmailField email = find(EmailField.class).withLabel("Email address").single();
        TextField phone = find(TextField.class).withLabel("Phone number").single();
        TextArea feedback = find(TextArea.class).withLabel("Feedback").single();

        assertTrue(test(firstName).isUsable());
        assertTrue(test(lastName).isUsable());
        assertTrue(test(email).isUsable());
        assertTrue(test(phone).isUsable());
        assertTrue(test(feedback).isUsable());

        test(firstName).setValue("Alex");
        test(lastName).setValue("Rivera");
        test(email).setValue("alex@example.com");
        test(phone).setValue("555-0199");
        test(feedback).setValue("Great local bike support");

        assertEquals("Alex", firstName.getValue());
        assertEquals("Rivera", lastName.getValue());
        assertEquals("alex@example.com", email.getValue());
        assertEquals("555-0199", phone.getValue());
        assertEquals("Great local bike support", feedback.getValue());

        //send message check
        Button send = find(Button.class).withText("Send a Message").single();
        assertTrue(test(send).isUsable());

        //ancor checks
        List<Anchor> anchors = find(Anchor.class).all();

        Anchor emailLink = anchors.stream().filter(a -> "mailto:jamestaylor314@u.boisestate.edu".equals(a.getHref())).findFirst().orElseThrow();

        Anchor phoneLink = anchors.stream().filter(a -> "tel:2087605530".equals(a.getHref())).findFirst().orElseThrow();

        assertTrue(test(emailLink).isUsable());
        assertTrue(test(phoneLink).isUsable());

        assertTrue(emailLink.getChildren().anyMatch(Icon.class::isInstance));
        assertTrue(phoneLink.getChildren().anyMatch(Icon.class::isInstance));

    }

    // DashboardView

    @Test
    @SuppressWarnings({ "unchecked", "null" })
    @WithMockUser(username = "Admin", roles = {"USER"})
    void dashboardViewTest() {
        DashboardView view = navigate(DashboardView.class);
        assertNotNull(view);
        
        //card verification
        List<String> expectedCardTitles = List.of("products", "Most active area", "Growth","weight Saved", "Tyres","Tubes", "Batteries", "cost", "Revenue", "Expenses", "Net Change", "Upcoming Deliveries", "Monthly Finances");

        List<Card> cards = find(Card.class).all();
        assertEquals(expectedCardTitles.size(), cards.size());

        for (String title : expectedCardTitles) {
            Card card = cards.stream().filter(c -> title.equals(c.getTitleAsText())).findFirst().orElseThrow(() -> new AssertionError("Missing Card with title: " + title));

            assertTrue(test(card).isUsable());
        }

        //grid checks
        List<Grid<String[]>> grids = (List<Grid<String[]>>) (List<?>) find(Grid.class).all();
        assertEquals(3, grids.size());
        grids.forEach(g -> assertTrue(test(g).isUsable()));

        //product grid check
        Grid<String[]> productsGrid = grids.stream().filter(g -> g.getColumns().stream().anyMatch(col -> "Name".equals(col.getHeaderText()))).findFirst().orElseThrow();
        
        assertEquals(List.of("Name", "Monthly", "Year", "Total"), productsGrid.getColumns().stream().map(Grid.Column::getHeaderText).toList());

        // upcoming delivery check
        Grid<String[]> upcomingDeliveriesGrid = grids.stream().filter(g -> g.getColumns().stream().anyMatch(col -> "Link".equals(col.getHeaderText()))).findFirst().orElseThrow();
        
        assertEquals(List.of("Product", "Location", "Due Date", "Link"), upcomingDeliveriesGrid.getColumns().stream().map(Grid.Column::getHeaderText).toList());

        // finances check
        Grid<String[]> monthlyFinancesGrid = grids.stream().filter(g -> g.getColumns().stream().anyMatch(col -> "Creditor/Debeteer".equals(col.getHeaderText()))).findFirst().orElseThrow();
        
        assertEquals(List.of("Creditor/Debeteer", "Flow Type", "Amount Due", "Reason", "Due Date"), monthlyFinancesGrid.getColumns().stream().map(Grid.Column::getHeaderText).toList());
        
        assertEquals(3, monthlyFinancesGrid.getListDataView().getItems().count());

    }

    // HomeView

    @SuppressWarnings("unchecked")
    @Test
    @WithAnonymousUser
    void homeViewTest() {
        HomeView view = navigate(HomeView.class);
        assertNotNull(view);
        

        //find centre link form check
        Select<String> select = find(Select.class).withLabel("What would you like to recycle?").single();
        assertTrue(test(select).isUsable());
        assertEquals("All Materials", select.getValue());
        assertTrue(select.getListDataView().getItems().toList().containsAll(List.of("All Materials", "Li-ion Batteries ", "Tubes", "Tyres")));
        test(select).selectItem("Tyres");
        assertEquals("Tyres", select.getValue());

        //test distance options
        Select<String> distance = find(Select.class).withValue("5 Miles").single();
        assertTrue(test(distance).isUsable());
        assertEquals("5 Miles", distance.getValue());
        assertTrue(distance.getListDataView().getItems().toList().containsAll(List.of("5 Miles", "15 Miles","All")));
        test(distance).selectItem("All");
        assertEquals("All", distance.getValue());

        //test postcode field
        TextField postcodeField = find(TextField.class).withPlaceholder("Enter your postcode").single();
        assertTrue(test(postcodeField).isUsable());
        test(postcodeField).setValue("SW1A 1AA");
        assertEquals("SW1A 1AA", postcodeField.getValue());

        //tests buttons
        Button findButton = find(Button.class).withText("find your center").single();
        assertTrue(test(findButton).isUsable());

        Button moreButton = find(Button.class).withText("Find out more").single();
        assertTrue(test(moreButton).isUsable());

        Button becomeButton = find(Button.class).withText("Become a centre").single();
        assertTrue(test(becomeButton).isUsable());
    }

    // LocationsView

    @SuppressWarnings({ "unchecked", "null" })
    @Test
    @WithMockUser(username = "Admin", roles = {"USER"})
    void locationsViewTest() {
        LocationsView view = navigate(LocationsView.class);
        assertNotNull(view);
        
         //checks that the grid exists
        Grid<String[]> grid = find(Grid.class).single();
        assertTrue(test(grid).isUsable());

        List<String> headers = grid.getColumns().stream().map(Grid.Column::getHeaderText).toList();
        assertEquals(List.of("Location", "Product",  "Status", "Join Date", "City", "Postcode", "Contact"), headers);

        //checks that the search fields are usable
        TextField productSearch = find(TextField.class).withPlaceholder("Product").single();
        TextField locationSearch = find(TextField.class).withPlaceholder("Location").single();
        TextField statusSearch = find(TextField.class).withPlaceholder("Status").single();
        TextField joinSearch = find(TextField.class).withPlaceholder("Join Date").single();
        TextField citySearch = find(TextField.class).withPlaceholder("City").single();
        TextField postcodeSearch = find(TextField.class).withPlaceholder("Postcode").single();
        TextField contactSearch = find(TextField.class).withPlaceholder("Contact").single();


        assertTrue(test(productSearch).isUsable());
        assertTrue(test(locationSearch).isUsable());
        assertTrue(test(statusSearch).isUsable());
        assertTrue(test(joinSearch).isUsable());
        assertTrue(test(citySearch).isUsable());
        assertTrue(test(postcodeSearch).isUsable());
        assertTrue(test(contactSearch).isUsable());

        //search field tests
        TextField[] testArray = new TextField[] {locationSearch, productSearch, statusSearch, joinSearch, citySearch, postcodeSearch, contactSearch};
        String[] terms = new String[] {"Spoke", "Tyres", "Inactive", "2024", "London", "SW1A", "info@"};
        int[] rowArrayIndex = new int[] {0, 5, 1, 3, 2, 4, 6};

        for (int i = 0; i < testArray.length; i++) {
            final int dataIndex = rowArrayIndex[i];
            final String expected = terms[i].toLowerCase();

            test(testArray[i]).setValue(terms[i]);
            List<String[]> items = grid.getListDataView().getItems().toList();

            List<String[]> badRows = items.stream().filter(r -> r[dataIndex] == null || !r[dataIndex].toLowerCase().contains(expected)).toList();

            assertEquals(0, badRows.size(),"Term '" + terms[i] + "' on row[" + dataIndex + "] failed on: "+ (badRows.isEmpty() ? "none" : java.util.Arrays.toString(badRows.get(0))));

            test(testArray[i]).setValue("");
        }

        //page option tests

        Button directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-forward") || iconAttr.endsWith(":arrow-forward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();

        directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-backward") || iconAttr.endsWith(":arrow-backward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();

        Select<Integer> select = (Select<Integer>) find(Select.class).withLabel("Items").single();
        assertTrue(test(select).isUsable());
        assertEquals(50, select.getValue());
        assertTrue(select.getListDataView().getItems().toList().containsAll(List.of(5, 10, 25, 50, 100)));

        select.setValue(25);
        assertEquals(25, select.getValue());
    }

    // loginView

    @Test
    @WithAnonymousUser
    void loginViewTest() {
        loginView view = navigate(loginView.class);
        assertNotNull(view);
        
        //checks the fill forms exist
        LoginOverlay overlay = find(LoginOverlay.class).single();
        assertTrue(overlay.isOpened());
        assertEquals("login", overlay.getAction());
        assertEquals("Sign in to your account", overlay.getDescription());
        assertFalse(overlay.isForgotPasswordButtonVisible());

        //chceks exit button exist
        Button exitButton = find(Button.class).withText("X").single();
        assertTrue(test(exitButton).isUsable());
        test(exitButton).click();
        assertEquals("", UI.getCurrent().getInternals().getActiveViewLocation().getPath());
        
        //checks that an error will happen
        UI.getCurrent().navigate(loginView.class, QueryParameters.fromString("error=true"));
        LoginOverlay overlay1 = find(LoginOverlay.class).single();
        assertTrue(overlay1.isError());
        assertTrue(overlay1.isOpened());
    }

    // ProductsView
    @SuppressWarnings({ "unchecked", "null", "unlikely-arg-type" })
    @Test
    @WithMockUser(username = "Admin", roles = {"USER"})
    void productsViewTest() {
        ProductsView view = navigate(ProductsView.class);
        assertNotNull(view);
        

        
        //checks that the grid exists
        Grid<String[]> grid = find(Grid.class).single();
        assertTrue(test(grid).isUsable());

        List<String> headers = grid.getColumns().stream().map(Grid.Column::getHeaderText).toList();
        assertEquals(List.of("Name", "Price", "SKU", "Collected", "Waiting"), headers);

        //checks that the search fields are usable
        TextField nameSearch = find(TextField.class).withPlaceholder("Name").single();
        TextField priceSearch = find(TextField.class).withPlaceholder("Price").single();
        TextField skuSearch = find(TextField.class).withPlaceholder("SKU").single();
        TextField collectedSearch = find(TextField.class).withPlaceholder("Collected").single();
        TextField waitingSearch = find(TextField.class).withPlaceholder("Waiting").single();

        assertTrue(test(nameSearch).isUsable());
        assertTrue(test(priceSearch).isUsable());
        assertTrue(test(skuSearch).isUsable());
        assertTrue(test(collectedSearch).isUsable());
        assertTrue(test(waitingSearch).isUsable());

        //search field tests
        TextField[] testArray = new TextField[] {nameSearch, priceSearch, skuSearch, collectedSearch, waitingSearch};
        ListDataProvider<String[]> dp = (ListDataProvider<String[]>) grid.getDataProvider();
        String[] terms = new String[] {"tyres", "1.50", "T150", "4", "5"};

        for (int i = 0; i < testArray.length; i++) {
            final int colIndex = i;
            final String expected = terms[i].toLowerCase();

            test(testArray[i]).setValue(terms[i]);

            List<String[]> matching = dp.getItems().stream().filter(dp.getFilter()).filter(r -> r[colIndex] != null && r[colIndex].toLowerCase().contains(expected)).toList();

            assertFalse(matching.isEmpty(),"Expected matching rows for '" + terms[i] + "' on col " + colIndex);

            test(testArray[i]).setValue("");
        }

        //page option tests

        Button directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-forward") || iconAttr.endsWith(":arrow-forward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();

        directionButton = find(Button.class).all().stream().filter(btn -> {
            String iconAttr = btn.getIcon() != null ? btn.getIcon().getElement().getAttribute("icon"): btn.getChildren()
            .filter(Icon.class::isInstance).map(c -> c.getElement().getAttribute("icon")).findFirst().orElse(null);
            return iconAttr != null && (iconAttr.equals("arrow-backward") || iconAttr.endsWith(":arrow-backward"));
        }).findFirst().orElseThrow();

        assertTrue(test(directionButton).isUsable());
        test(directionButton).click();

        Select<Integer> select = (Select<Integer>) find(Select.class).withLabel("Items").single();
        assertTrue(test(select).isUsable());
        assertEquals(50, select.getValue());
        assertTrue(select.getListDataView().getItems().toList().containsAll(List.of(5, 10, 25, 50, 100)));

        select.setValue(25);
        assertEquals(25, select.getValue());
    }

    // ProfileView

    @Test
    @WithMockUser(username = "Admin", roles = {"USER"})
    void profileViewTest() {
        ProfileView view = navigate(ProfileView.class);
        assertNotNull(view);
        
        // button checks

        Button editAvatarButton = find(Button.class).withText("Edit Avatar").single();
        Button deleteButton = find(Button.class).withText("Delete Avatar").single();
        Button updateButton = find(Button.class).withText("Update Password").single();
        Button editButton = find(Button.class).withText("Edit Name").single();
        Button emailButton = find(Button.class).withText("Edit Email").single();

        Button[] buttonList = new Button[]{editAvatarButton, deleteButton, updateButton, editButton, emailButton};

        for(int i = 0 ; i < buttonList.length; i ++){
            final int pos = i;
            assertTrue(test(buttonList[pos]).isUsable());
        }

        //check that the avatar exists
        Avatar profileAvatar = find(Avatar.class).all().stream().filter(a -> a.getWidth() != null || a.getHeight() != null).findFirst().orElseThrow();

        assertNotNull(profileAvatar);
        assertTrue(test(profileAvatar).isUsable());

        //fill form check

        // Locate fields (nameField uses the current username as its placeholder)
        TextField nameField = find(TextField.class).all().stream().filter(tf -> tf.hasClassName("search-input")).findFirst().orElseThrow();
        EmailField emailField = find(EmailField.class).single();

        assertTrue(test(nameField).isUsable());
        assertTrue(test(emailField).isUsable());

        test(nameField).setValue("Admin1");
        assertEquals("Admin1", nameField.getValue());

        test(emailField).setValue("example@example.com");
        assertEquals("example@example.com", emailField.getValue());
        assertFalse(emailField.isInvalid());
    }

    //helper methods
    private void assertRedirectedToLogin(Class<? extends Component> targetView) {
        assertThrows(IllegalArgumentException.class, () -> navigate(targetView));
        assertEquals(loginView.class, getCurrentView().getClass());
    }

}