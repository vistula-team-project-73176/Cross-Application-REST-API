package vistula.edu.pl.CRUD_App;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.KeyNotifier;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

@SpringComponent
@UIScope
public class ProductEditor extends VerticalLayout implements KeyNotifier {

    private final ProductRepository repository;

    private Product product;

    /* Fields to edit properties in Product entity */
    TextField name = new TextField("Name");
    TextField description = new TextField("Description");
    BigDecimalField price = new BigDecimalField("Price");
    IntegerField stock = new IntegerField("Stock");

    /* Action buttons */
    Button save = new Button("Save", VaadinIcon.CHECK.create());
    Button cancel = new Button("Cancel");
    Button delete = new Button("Delete", VaadinIcon.TRASH.create());
    HorizontalLayout actions = new HorizontalLayout(save, cancel, delete);

    Binder<Product> binder = new Binder<>(Product.class);
    private ChangeHandler changeHandler;

    @Autowired
    public ProductEditor(ProductRepository repository) {
        this.repository = repository;

        price.setPrefixComponent(new com.vaadin.flow.component.html.Span("$"));
        stock.setMin(0);

        add(name, description, price, stock, actions);

        // bind using naming convention
        binder.bindInstanceFields(this);

        setSpacing(true);

        save.getElement().getThemeList().add("primary");
        delete.getElement().getThemeList().add("error");

        addKeyPressListener(Key.ENTER, e -> save());

        save.addClickListener(e -> save());
        delete.addClickListener(e -> delete());
        cancel.addClickListener(e -> editProduct(product));
        setVisible(false);
    }

    void delete() {
        repository.delete(product);
        changeHandler.onChange();
    }

    void save() {
        // Guard against empty fields coming from the form
        if (product.getPrice() == null) {
            product.setPrice(BigDecimal.ZERO);
        }
        repository.save(product);
        changeHandler.onChange();
    }

    public interface ChangeHandler {
        void onChange();
    }

    public final void editProduct(Product p) {
        if (p == null) {
            setVisible(false);
            return;
        }
        final boolean persisted = p.getId() != null;
        if (persisted) {
            product = repository.findById(p.getId()).get();
        } else {
            product = p;
        }
        cancel.setVisible(persisted);

        binder.setBean(product);

        setVisible(true);

        name.focus();
    }

    public void setChangeHandler(ChangeHandler h) {
        changeHandler = h;
    }
}