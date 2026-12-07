package org.vaadin.application.views;

import java.util.ArrayList;
import java.util.List;

import org.vaadin.application.databaseCommands;
import org.vaadin.application.layout.DashboardLayout;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import jakarta.annotation.security.PermitAll;

@PageTitle("Deliveries & Collections")
@Route(value = "hub/DeliveriesAndCollections", layout = DashboardLayout.class)
@PermitAll

public class CollectionsView extends VerticalLayout  implements AfterNavigationObserver{

    private final databaseCommands dbCommands;
    private final Grid<String[]> grid = new Grid<>();
    private  ListDataProvider<String[]> dataProvider = new ListDataProvider<>(new ArrayList<>());

    private int limit = 50;
    private  int currPage = 1;
    private int maxPage;

    public CollectionsView(databaseCommands dbcommands) {
        this.dbCommands = dbcommands;
        maxPage = (int)Math.ceilDiv(dbcommands.countCollections(), limit);

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassName("dashboard");
        
        VerticalLayout fullView = new VerticalLayout();
        fullView.setSizeFull();
        fullView.setWidthFull();
        fullView.setHeightFull();
        fullView.setSpacing(true);
        fullView.setPadding(false);

        Grid.Column<String[]> colProduct = grid.addColumn(row -> row[0]).setHeader("Product").setSortable(true);
        Grid.Column<String[]> colLocation = grid.addColumn(row -> row[1]).setHeader("Location").setSortable(true);
        Grid.Column<String[]> colDue = grid.addColumn(row -> row[2]).setHeader("Due Date").setSortable(true);
        Grid.Column<String[]> colStatus = grid.addColumn(row -> row[3]).setHeader("Status").setSortable(true);
        Grid.Column<String[]> colService = grid.addColumn(row -> row[4]).setHeader("Service").setSortable(true);
        //db pull

        grid.setItems(dataProvider);
        grid.setPageSize(25);
        grid.setSizeFull();
        grid.setHeightFull();
        grid.addThemeVariants(GridVariant.COLUMN_BORDERS);
        grid.addThemeVariants(GridVariant.ROW_STRIPES);


        //search sections
        TextField searchProduct = new TextField();
        searchProduct.setPlaceholder("Product");

        TextField searchLocation = new TextField();
        searchLocation.setPlaceholder("Location");

        TextField searchDue = new TextField();
        searchDue.setPlaceholder("Due Date");

        TextField searchStatus = new TextField();
        searchStatus.setPlaceholder("Status");

        TextField searchService = new TextField();
        searchService.setPlaceholder("Service");


        for (TextField tf : new TextField[]{searchProduct, searchLocation, searchDue, searchStatus, searchService}) {
            tf.setWidthFull();
            tf.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
            tf.setValueChangeMode(ValueChangeMode.EAGER);
            tf.addValueChangeListener(e -> dataProvider.refreshAll());
        }

        HeaderRow searchHeaderRow = grid.prependHeaderRow();
        searchHeaderRow.getCell(colProduct).setComponent(searchProduct);
        searchHeaderRow.getCell(colLocation).setComponent(searchLocation);
        searchHeaderRow.getCell(colDue).setComponent(searchDue);
        searchHeaderRow.getCell(colStatus).setComponent(searchStatus);
        searchHeaderRow.getCell(colService).setComponent(searchService);

    dataProvider.setFilter(row -> {
        String productFilter = searchProduct.getValue() == null ? "" : searchProduct.getValue().toLowerCase();
        String locationFilter = searchLocation.getValue() == null ? "" : searchLocation.getValue().toLowerCase();
        String dueFilter = searchDue.getValue() == null ? "" : searchDue.getValue().toLowerCase();
        String statusFilter = searchStatus.getValue() == null ? "" : searchStatus.getValue().toLowerCase();
        String serviceFilter = searchService.getValue() == null ? "" : searchService.getValue().toLowerCase();

        boolean matchesProduct = row[0] != null && row[0].toLowerCase().contains(productFilter);
        boolean matchesLocation = row[1] != null && row[1].toLowerCase().contains(locationFilter);
        boolean matchesDue = row[2] != null && row[2].toLowerCase().contains(dueFilter);
        boolean matchesStatus = row[3] != null && row[3].toLowerCase().contains(statusFilter);
        boolean matchesService = row[4] != null && row[3].toLowerCase().contains(serviceFilter);


        return matchesLocation && matchesProduct && matchesStatus && matchesDue && matchesService;
    });
        //page swithcing info
        Span pageData = new Span("Page " + currPage + " of " + maxPage);
        
        Select<Integer> wantedLimit = new Select<Integer>();
        wantedLimit.setLabel("Items");
        wantedLimit.setItems(5, 10, 25, 50, 100);
        wantedLimit.setValue(50);
        wantedLimit.setWidth("5rem");

        wantedLimit.addValueChangeListener(event -> {
            Integer selected = event.getValue();
            if (selected != limit) {
                limit = selected;
                maxPage = (int)Math.ceilDiv(dbcommands.countCollections(), limit);
                currPage = 1;
                pageData.setText("Page " + currPage + " of " + maxPage);

                //refreshes table
                updateTable(0, limit);
            }
        });

        Icon backArrow = VaadinIcon.ARROW_BACKWARD.create();
        backArrow.setSize("1.5rem");
        Button backPage = new Button(backArrow, e ->{
            if( currPage > 1){
                currPage --;
                pageData.setText("Page " + currPage + " of " + maxPage);
                updateTable((currPage - 1) * limit, limit);
            }
        });

        Icon forwardArrow = VaadinIcon.ARROW_FORWARD.create();
        forwardArrow.setSize("1.5rem");
        Button forwardPage = new  Button(forwardArrow, e ->{
            if( currPage < maxPage){
                currPage ++;
                pageData.setText("Page " + currPage + " of " + maxPage);
                updateTable((currPage - 1) * limit, limit);
            }
        });
        
        HorizontalLayout pageInfo = new HorizontalLayout(wantedLimit, backPage, pageData, forwardPage);
        pageInfo.setWidthFull();
        pageInfo.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        pageInfo.setAlignItems(FlexComponent.Alignment.BASELINE);


        fullView.add(grid, pageInfo);
        add(fullView);
    }
    

    public void afterNavigation(AfterNavigationEvent event) {
        List<String[]> dbData = dbCommands.allCollectionInfo(0, 50);
        dataProvider.getItems().clear();
        if (dbData != null) {
            dataProvider.getItems().addAll(dbData);
        }
        dataProvider.refreshAll();
    }
    
    private void updateTable(int newOff, int newLim){
        dataProvider.getItems().clear();
        dataProvider.getItems().addAll(dbCommands.allCollectionInfo(newOff, newLim));
        dataProvider.refreshAll();
    }
}