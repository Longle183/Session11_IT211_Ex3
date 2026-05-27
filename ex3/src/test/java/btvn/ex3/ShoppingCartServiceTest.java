package btvn.ex3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    private Product product;

    private ShoppingCart cart;

    @BeforeEach
    void setUp() {

        product = new Product("P01", 10, 100);

        cart = new ShoppingCart("U01");

        cart.getItems().add(
                new CartItem("P01", 2, 100)
        );
    }

    // 1
    @Test
    void addProductToCart_success() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.addProductToCart("U01", "P01", 2);

        verify(cartRepository).save(cart);

        assertThat(cart.getItems().get(0).getQuantity())
                .isEqualTo(4);
    }

    // 2
    @Test
    void addProductToCart_shouldCreateNewCart() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.empty());

        shoppingCartService.addProductToCart("U01", "P01", 2);

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(ShoppingCart.class);

        verify(cartRepository).save(captor.capture());

        ShoppingCart savedCart = captor.getValue();

        assertThat(savedCart.getItems()).hasSize(1);
    }

    // 3
    @Test
    void addProductToCart_shouldFailWhenProductNotFound() {

        when(productRepository.findById("P99"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                shoppingCartService.addProductToCart("U01", "P99", 2)
        )
                .isInstanceOf(IllegalArgumentException.class);

        verify(cartRepository, never()).save(any());
    }

    // 4
    @Test
    void addProductToCart_shouldFailWhenStockNotEnough() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                shoppingCartService.addProductToCart("U01", "P01", 20)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("stock");

        verify(cartRepository, never()).save(any());
    }

    // 5
    @Test
    void addProductToCart_shouldFailWhenQuantityInvalid() {

        assertThatThrownBy(() ->
                shoppingCartService.addProductToCart("U01", "P01", 0)
        )
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(productRepository);
    }

    // 6
    @Test
    void updateProductQuantity_success() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.updateProductQuantity(
                "U01",
                "P01",
                5
        );

        assertThat(cart.getItems().get(0).getQuantity())
                .isEqualTo(5);

        verify(cartRepository).save(cart);
    }

    // 7
    @Test
    void updateProductQuantity_shouldFailWhenStockReducedByAnotherUser() {

        // tồn kho mới sau khi user khác mua
        product.setStock(4);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        assertThatThrownBy(() ->
                shoppingCartService.updateProductQuantity(
                        "U01",
                        "P01",
                        7
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("stock");

        verify(cartRepository, never()).save(any());
    }

    // 8
    @Test
    void updateProductQuantity_shouldUpdateLatestPrice() {

        product.setPrice(150);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.updateProductQuantity(
                "U01",
                "P01",
                3
        );

        assertThat(cart.getItems().get(0).getPrice())
                .isEqualTo(150);
    }

    // 9
    @Test
    void removeProductFromCart_success() {

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService.removeProductFromCart(
                "U01",
                "P01"
        );

        assertThat(cart.getItems()).isEmpty();

        verify(cartRepository).save(cart);
    }

    // 10
    @Test
    void removeProductFromCart_whenProductDeletedFromSystem() {

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        when(productRepository.findById("P01"))
                .thenReturn(Optional.empty());

        shoppingCartService.removeProductFromCart(
                "U01",
                "P01"
        );

        assertThat(cart.getItems()).isEmpty();

        verify(cartRepository).save(cart);
    }
}