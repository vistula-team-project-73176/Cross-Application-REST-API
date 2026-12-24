package vistula.edu.pl.CRUD_App;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Route
public class MainView extends VerticalLayout {

    private final ProductRepository repo;
    private final ProductEditor editor;
    private final PartnerProductClient partnerClient;

    private final Grid<Product> grid = new Grid<>(Product.class);
    private final TextField filter = new TextField();
    private final Button addNewBtn = new Button("New product", VaadinIcon.PLUS.create());
    private final Button sortNameBtn = new Button("Sort by Name", VaadinIcon.ARROW_UP.create());

    private final Grid<PartnerProductClient.PartnerProduct> partnerGrid = new Grid<>();
    private final Span partnerStatus = new Span();

    private boolean isAscending = true;

    public MainView(
            ProductRepository repo,
            ProductEditor editor,
            PartnerProductClient partnerClient
    ) {
        this.repo = repo;
        this.editor = editor;
        this.partnerClient = partnerClient;

        H2 localHeader = new H2("Our Products — Student 73176");

        HorizontalLayout actions = new HorizontalLayout(filter, addNewBtn, sortNameBtn);

        grid.setHeight("300px");
        grid.setColumns("id", "name", "description", "price", "stock");
        grid.getColumnByKey("id").setWidth("50px").setFlexGrow(0);

        Grid.Column<Product> nameColumn = grid.getColumnByKey("name")
                .setComparator((p1, p2) -> {
                    String name1 = p1.getName() != null ? p1.getName() : "";
                    String name2 = p2.getName() != null ? p2.getName() : "";
                    return name1.compareToIgnoreCase(name2);
                });

        filter.setPlaceholder("Filter our products by name");

        sortNameBtn.addClickListener(e -> {
            if (isAscending) {
                grid.sort(Collections.singletonList(
                        new GridSortOrder<>(nameColumn, SortDirection.ASCENDING)
                ));
                sortNameBtn.setIcon(VaadinIcon.ARROW_UP.create());
            } else {
                grid.sort(Collections.singletonList(
                        new GridSortOrder<>(nameColumn, SortDirection.DESCENDING)
                ));
                sortNameBtn.setIcon(VaadinIcon.ARROW_DOWN.create());
            }
            isAscending = !isAscending;
        });

        filter.setValueChangeMode(ValueChangeMode.LAZY);
        filter.addValueChangeListener(e -> listProducts(e.getValue()));

        grid.asSingleSelect().addValueChangeListener(e ->
                editor.editProduct(e.getValue())
        );

        addNewBtn.addClickListener(e ->
                editor.editProduct(new Product("", "", BigDecimal.ZERO, 0))
        );

        editor.setChangeHandler(() -> {
            editor.setVisible(false);
            listProducts(filter.getValue());
        });

        H2 partnerHeader = new H2("External Supplier Products — Sean Mashava (73484)");

        partnerGrid.setHeight("300px");
        partnerGrid.addColumn(PartnerProductClient.PartnerProduct::id).setHeader("ID");
        partnerGrid.addColumn(PartnerProductClient.PartnerProduct::name).setHeader("Name");
        partnerGrid.addColumn(PartnerProductClient.PartnerProduct::description)
                .setHeader("Description");
        partnerGrid.addColumn(PartnerProductClient.PartnerProduct::price).setHeader("Price");
        partnerGrid.addColumn(PartnerProductClient.PartnerProduct::stock).setHeader("Stock");

        Button refreshPartnerBtn = new Button("Refresh partner products");
        refreshPartnerBtn.addClickListener(e -> loadPartnerProducts());

        add(localHeader, actions, grid, editor,
                partnerHeader, partnerStatus, refreshPartnerBtn, partnerGrid);

        listProducts(null);
        loadPartnerProducts();
    }

    private void listProducts(String filterText) {
        if (StringUtils.hasText(filterText)) {
            grid.setItems(repo.findByNameContainingIgnoreCase(filterText));
        } else {
            grid.setItems(repo.findAll());
        }
    }

    private void loadPartnerProducts() {
        Optional<List<PartnerProductClient.PartnerProduct>> result =
                partnerClient.fetchProducts();

        if (result.isPresent()) {
            partnerGrid.setItems(result.get());
            partnerStatus.setText("Source: partner's REST API");
        } else {
            partnerGrid.setItems(List.of());
            partnerStatus.setText(
                    "Partner API unavailable. Your local products are still available."
            );
        }
    }
}