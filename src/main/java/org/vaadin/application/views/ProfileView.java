package org.vaadin.application.views;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import org.springframework.security.core.userdetails.UserDetails;
import org.vaadin.application.databaseCommands;
import org.vaadin.application.layout.DashboardLayout;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;

import jakarta.annotation.security.PermitAll;

@PageTitle("Profile")
@Route(value = "hub/Profile", layout = DashboardLayout.class)
@PermitAll

public class ProfileView extends VerticalLayout {

    private final databaseCommands dbCommands;
    private String selectedAvatarUrl;

    public ProfileView(AuthenticationContext authContext, databaseCommands dbcommands) {
        this.dbCommands = dbcommands;

        setPadding(true);
        setSpacing(true);

        addClassName("profile-view");
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);

        Card profileCard = new Card();
        profileCard.setSizeFull();
        profileCard.getStyle().set("padding", "5rem");

        //profile image upadte section
        HorizontalLayout imageChoice = new HorizontalLayout();
        imageChoice.setSpacing(true);
        imageChoice.setWidthFull();
        imageChoice.setAlignItems(Alignment.CENTER);

        VerticalLayout buttonLayout = new VerticalLayout();

        Avatar avatar = DashboardLayout.createUserAvatarLARGE(authContext, dbcommands.getAvatar(currentUsername(authContext)));
        Button edit = new Button("Edit Avatar", e ->{
            ComboBox<String> choices = avatarOptions();
            buttonLayout.add(choices);
            choices.addValueChangeListener(event ->{
                String selected = event.getValue();
                dbCommands.updateAvatar(currentUsername(authContext), selected);

                //update viewed avatar and remove combobox
                avatar.setImage(selected);

                UI.getCurrent().getChildren()
                    .filter(DashboardLayout.class::isInstance)
                    .map(DashboardLayout.class::cast)
                    .findFirst()
                    .ifPresent(layout -> layout.updateUserAvatar(selected));

                buttonLayout.remove(choices);
                
            });
        });
        Button delete = new Button("Delete Avatar", e -> {
            dbCommands.deleteAvatar(currentUsername(authContext));
            
            //update image display
            avatar.setImage(null);
            UI.getCurrent().getChildren()
                .filter(DashboardLayout.class::isInstance)
                .map(DashboardLayout.class::cast)
                .findFirst()
                .ifPresent(layout -> layout.updateUserAvatar(null));

        });

        buttonLayout.add(edit, delete);
        buttonLayout.setPadding(false);
        buttonLayout.setSpacing(true);

        imageChoice.add(avatar, buttonLayout);

        //general user info section
        VerticalLayout profileInfo = new VerticalLayout();
        profileInfo.setPadding(false);
        profileInfo.setSpacing(true);
        profileInfo.setWidth("auto");

        HorizontalLayout name = new HorizontalLayout();
        name.setSpacing(true);
        name.setAlignItems(Alignment.CENTER);

        TextField nameField = new TextField();
        nameField.setPlaceholder(currentUsername(authContext));
        nameField.addClassName("search-input");
        nameField.getStyle().set("margin-bottom", "0.2rem");

        Button editName = new Button("Edit Name", e ->{
            if(nameField.getValue().matches("^[a-zA-Z0-9]+$")){
                dbCommands.updateUsername(currentUsername(authContext), nameField.getValue());
                Notification.show("Username Updated Successfully loging user out for security");
                
                //delayed logout
                UI ui = e.getSource().getUI().orElse(UI.getCurrent());
                CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS).execute(() -> {
                    if (ui != null && !ui.isClosing()) {
                            ui.access(authContext::logout);
                    }
                });
            }
            else{
                Notification.show("Username must only contain alpha-numerical values");
            }
        });
        name.add(nameField, editName);

        HorizontalLayout email = new HorizontalLayout();
        email.setSpacing(true);
        email.setAlignItems(Alignment.CENTER);

        EmailField emailField = new EmailField();
        emailField.setPlaceholder(dbCommands.getEmail(currentUsername(authContext)));
        emailField.addClassName("search-input");
        emailField.getStyle().set("margin-bottom", "0.2rem");
        

        Button editEmail = new Button("Edit Email", e ->{
            if(!emailField.isEmpty() && !emailField.isInvalid()){
                dbCommands.updateEmail(currentUsername(authContext), emailField.getValue());
                Notification.show("Email updated succesfully");
                emailField.setPlaceholder(dbCommands.getEmail(currentUsername(authContext)));
            }
            else{
                    emailField.setErrorMessage("Enter a valid email address");
                }
            });
        email.add(emailField, editEmail);

        HorizontalLayout update = new HorizontalLayout();
        update.setSpacing(true);
        update.setAlignItems(Alignment.CENTER);

        Button updatePassword = new Button("Update Password", e ->{
            Dialog dialog = new Dialog();

            dialog.setHeaderTitle("New Password");

            TextField newPassField = new TextField("Enter new Password");
            TextField rePassField = new TextField("Re-enter new Password");

            FormLayout dialogLayout = new FormLayout(newPassField, rePassField);
            dialogLayout.setAutoResponsive(true);
            dialogLayout.setColumnWidth("18rem");
            dialogLayout.setExpandFields(true);

            dialog.add(dialogLayout);

            Button saveButton = new Button("Update", e1 ->{
                if(newPassField.getValue().equals(rePassField.getValue())){
                    if(passCheck(newPassField.getValue())){
                        dbcommands.updatePass(currentUsername(authContext), newPassField.getValue());
                        dialog.close();
                    }
                    else{
                        Notification.show("Password must be at least 12 characters long, contain at least 1 of each uppercase, lowercase, number and special character(excluding spaces)");
                    }
                }
                
                else{
                    Notification.show("Password doesn't match");
                };
            });
            Button cancelButton = new Button("Cancel", e1 -> dialog.close());

            dialog.getFooter().add(cancelButton);
            dialog.getFooter().add(saveButton);
            dialog.open();
        });

        Button deleteAccount = new Button("Delete Account", e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("THIS ACTION WILL DELETE YOUR ACCOUNT");
            dialog.setText("This will remove your account are you sure you wish to proceed?");

            dialog.setCancelable(true);
            dialog.addCancelListener(event -> dialog.close());

            dialog.setRejectable(true);
            dialog.setConfirmText("Yes");
            dialog.addConfirmListener(event -> dbCommands.deleteAcc(currentUsername(authContext)));

            dialog.setRejectText("No");
            dialog.addRejectListener(event -> dialog.close());
            dialog.open();
        });
        update.add(updatePassword, deleteAccount);

        profileInfo.add(name, email, update);

        HorizontalLayout infoRow = new HorizontalLayout(profileInfo);
        infoRow.setWidthFull();
        infoRow.setJustifyContentMode(JustifyContentMode.END);

        profileCard.add(imageChoice, infoRow);
        add(profileCard);
    }

    private static String currentUsername(AuthenticationContext authContext) {
        return Optional.ofNullable(authContext)
                .flatMap(ctx -> ctx.getAuthenticatedUser(Object.class))
                .map(principal -> {
                    if (principal instanceof UserDetails details) {
                        return details.getUsername();
                    }
                    return principal.toString();
                })
                .orElse("");
    }
    
    private static final Pattern passPattern = Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s])\\S+$");

    public boolean passCheck(String password){
        
        // password contents check criteria
        if( password.length() >= 12){
            return password !=  null && passPattern.matcher(password).matches();
        }
        return false;
    }

    public ComboBox<String> avatarOptions() {
        ComboBox<String> comboBox = new ComboBox<>("Avatar");
        List<String> urls = IntStream.rangeClosed(1, 8).mapToObj(i -> "/images/avatars/avatar_" + i + ".webp").toList();

        comboBox.setItems(urls);
        comboBox.setItemLabelGenerator(url -> "Avatar " + url.replaceAll(".*avatar_(\\d+)\\.webp", "$1"));
        comboBox.setRenderer(new ComponentRenderer<>(url -> {
            HorizontalLayout row = new HorizontalLayout();
            row.setAlignItems(FlexComponent.Alignment.CENTER);

            Avatar avatar = new Avatar();
            avatar.setImage(url);

            Span label = new Span("Avatar " + url.replaceAll(".*avatar_(\\d+)\\.webp", "$1"));
            row.add(avatar, label);
            return row;
        }));

        comboBox.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                selectedAvatarUrl = e.getValue();
            }
        });
        return comboBox;
    }
}