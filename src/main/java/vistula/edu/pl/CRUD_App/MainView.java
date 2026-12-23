package vistula.edu.pl.CRUD_App;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.html.H2;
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

@Route
public class MainView extends VerticalLayout {

    private final ProductRepository repo;

    private final ProductEditor editor;

    final Grid<Product> grid;

    final TextField filter;

    private final Button addNewBtn;

    private final Button sortNameBtn;

    private boolean isAscending = true;

    public MainView(ProductRepository repo, ProductEditor editor) {
        this.repo = repo;
        this.editor = editor;
        this.grid = new Grid<>(Product.class);
        this.filter = new TextField();
        this.addNewBtn = new Button("New product", VaadinIcon.PLUS.create());

        this.sortNameBtn = new Button("Sort by Name", VaadinIcon.ARROW_UP.create());

        H2 tableHeader = new H2("List of Products");

        HorizontalLayout actions = new HorizontalLayout(filter, addNewBtn, sortNameBtn);

        add(tableHeader, actions, grid, editor);

        grid.setHeight("300px");
        grid.setColumns("id", "name", "description", "price", "stock");

        grid.getColumnByKey("id").setWidth("50px").setFlexGrow(0);

        Grid.Column<Product> nameColumn = grid.getColumnByKey("name")
                .setComparator((p1, p2) -> {
                    String name1 = p1.getName() != null ? p1.getName() : "";
                    String name2 = p2.getName() != null ? p2.getName() : "";
                    return name1.compareToIgnoreCase(name2);
                });

        filter.setPlaceholder("Filter by name");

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

        grid.asSingleSelect().addValueChangeListener(e -> {
            editor.editProduct(e.getValue());
        });

        addNewBtn.addClickListener(e -> editor.editProduct(
                new Product("", "", BigDecimal.ZERO, 0)));

        editor.setChangeHandler(() -> {
            editor.setVisible(false);
            listProducts(filter.getValue());
        });

        listProducts(null);
    }

    void listProducts(String filterText) {
        if (StringUtils.hasText(filterText)) {
            grid.setItems(repo.findByNameContainingIgnoreCase(filterText));
        } else {
            grid.setItems(repo.findAll());
        }
    }
}