package com.hoanganh.baitap10;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.hoanganh.baitap10.dto.ProductDTO;
import com.hoanganh.baitap10.dto.UserDTO;
import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.entity.OtpToken;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.CategoryRepository;
import com.hoanganh.baitap10.repository.OtpTokenRepository;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.security.CustomUserDetails;
import com.hoanganh.baitap10.service.IOtpService;
import com.hoanganh.baitap10.service.IProductService;
import com.hoanganh.baitap10.service.IUserService;

@SpringBootTest
@ActiveProfiles("test")
class ProductAndOtpTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private IOtpService otpService;

    @Autowired
    private OtpTokenRepository otpTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private IProductService productService;

    @Autowired
    private IUserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void otpServiceStoresHashedTokenLimitsAttemptsAndMarksUsed() {
        String email = "otp_test@videohub.vn";
        otpService.sendRegisterOtp(email, "OTP Tester");

        OtpToken token = otpTokenRepository
                .findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(email, "REGISTER")
                .orElse(null);
        assertThat(token).isNotNull();
        assertThat(token.getOtpHash()).startsWith("$2");

        // Nhập sai 1 lần -> attempts tăng lên 1
        assertThat(otpService.verifyRegisterOtp(email, "000000")).isFalse();
        OtpToken afterFail = otpTokenRepository
                .findTopByEmailAndTypeOrderByCreatedAtDesc(email, "REGISTER")
                .orElseThrow();
        assertThat(afterFail.getAttempts()).isEqualTo(1);

        // Đặt lại otpHash khớp với "123456" để kiểm tra verify thành công và chỉ dùng 1 lần
        afterFail.setOtpHash(passwordEncoder.encode("123456"));
        otpTokenRepository.save(afterFail);

        assertThat(otpService.verifyRegisterOtp(email, "123456")).isTrue();
        assertThat(otpService.verifyRegisterOtp(email, "123456")).isFalse();
    }

    @Test
    void productCrudSearchPaginationAndUserProductCountWork() throws Exception {
        User user01 = userRepository.findByUsernameOrEmailWithRole("user01").orElseThrow();
        CustomUserDetails principal = CustomUserDetails.fromUser(user01);

        long initialCount = productService.countProducts();

        // Create via ProductController
        mockMvc.perform(post("/products/create")
                        .with(user(principal))
                        .with(csrf())
                        .param("name", "Tai nghe Sony WH-1000XM5")
                        .param("description", "Chống ồn chủ động cao cấp")
                        .param("price", "7990000")
                        .param("imageUrl", "https://example.com/sony.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        assertThat(productService.countProducts()).isEqualTo(initialCount + 1);
        assertThat(productService.countByUser(user01.getId())).isGreaterThanOrEqualTo(3);

        // Search & Pagination
        mockMvc.perform(get("/products").param("keyword", "Sony").with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tai nghe Sony WH-1000XM5")));

        // Verify UserDTO productCount via UserService
        Page<UserDTO> userPage = userService.searchUsersDto("user01", PageRequest.of(0, 10));
        assertThat(userPage.getContent()).isNotEmpty();
        assertThat(userPage.getContent().get(0).getProductCount()).isGreaterThanOrEqualTo(3);

        // Delete created product
        Page<ProductDTO> found = productService.findAll("Sony", 0, 5);
        assertThat(found.getContent()).isNotEmpty();
        Long createdId = found.getContent().get(0).getId();

        mockMvc.perform(post("/products/delete/" + createdId)
                        .with(user(principal))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));

        assertThat(productService.countProducts()).isEqualTo(initialCount);
    }

    @Test
    void productsFilteredByCategoryDoNotOverlap() throws Exception {
        User user01 = userRepository.findByUsernameOrEmailWithRole("user01").orElseThrow();
        CustomUserDetails principal = CustomUserDetails.fromUser(user01);

        Category catJava = categoryRepository.findByCategoryname("Lập trình Java & Spring").orElseThrow();
        Category catDb = categoryRepository.findByCategoryname("Cơ sở dữ liệu").orElseThrow();

        mockMvc.perform(get("/products").param("id", String.valueOf(catJava.getCategoryid())).with(user(principal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Laptop Dell XPS 13")));

        Page<ProductDTO> javaProducts = productService.findAll("", catJava.getCategoryid(), 0, 10);
        Page<ProductDTO> dbProducts = productService.findAll("", catDb.getCategoryid(), 0, 10);

        assertThat(javaProducts.getContent()).isNotEmpty();
        assertThat(dbProducts.getContent()).isNotEmpty();
        assertThat(javaProducts.getContent().stream().map(ProductDTO::getName).toList())
                .doesNotContainAnyElementsOf(dbProducts.getContent().stream().map(ProductDTO::getName).toList());
    }
}
