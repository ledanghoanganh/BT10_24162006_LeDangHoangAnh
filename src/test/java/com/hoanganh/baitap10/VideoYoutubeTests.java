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
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.entity.Video;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.repository.VideoRepository;
import com.hoanganh.baitap10.security.CustomUserDetails;

@SpringBootTest
@ActiveProfiles("test")
class VideoYoutubeTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void youtubeHelperParsesAllSupportedFormatsAndIgnoresMp4() {
        Video watch = Video.builder().videoPath("https://www.youtube.com/watch?v=9SGDpanrc8U").build();
        assertThat(watch.isYoutubeVideo()).isTrue();
        assertThat(watch.getYoutubeId()).isEqualTo("9SGDpanrc8U");
        assertThat(watch.getYoutubeEmbedUrl()).isEqualTo("https://www.youtube.com/embed/9SGDpanrc8U?rel=0");
        assertThat(watch.getYoutubeThumbnailUrl()).isEqualTo("https://img.youtube.com/vi/9SGDpanrc8U/hqdefault.jpg");

        Video shortLink = Video.builder().videoPath("https://youtu.be/b9O9NI-fw3o").build();
        assertThat(shortLink.isYoutubeVideo()).isTrue();
        assertThat(shortLink.getYoutubeId()).isEqualTo("b9O9NI-fw3o");

        Video mp4 = Video.builder().videoPath("sample.mp4").build();
        assertThat(mp4.isYoutubeVideo()).isFalse();
        assertThat(mp4.getYoutubeEmbedUrl()).isNull();
    }

    @Test
    void seededYoutubeVideosRenderEmbedIframeOnDetailPage() throws Exception {
        assertThat(videoRepository.existsById("YT_SPRING_BOOT")).isTrue();
        assertThat(videoRepository.existsById("YT_GIT_GITHUB")).isTrue();

        mockMvc.perform(get("/video/detail").param("id", "YT_SPRING_BOOT"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("https://www.youtube.com/embed/9SGDpanrc8U?rel=0")));
    }

    @Test
    void userCanUploadVideoUsingYoutubeLinkWithAutoThumbnail() throws Exception {
        User user01 = userRepository.findByUsernameOrEmailWithRole("user01").orElseThrow();
        CustomUserDetails principal = CustomUserDetails.fromUser(user01);

        mockMvc.perform(post("/video/upload")
                        .with(user(principal))
                        .with(csrf())
                        .param("videoId", "YT_TEST_UPLOAD")
                        .param("title", "Video YouTube Test Upload")
                        .param("videoPathUrl", "https://youtu.be/dQw4w9WgXcQ"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/video"));

        Video saved = videoRepository.findById("YT_TEST_UPLOAD").orElse(null);
        assertThat(saved).isNotNull();
        assertThat(saved.isYoutubeVideo()).isTrue();
        assertThat(saved.getPoster()).isEqualTo("https://img.youtube.com/vi/dQw4w9WgXcQ/hqdefault.jpg");

        videoRepository.deleteById("YT_TEST_UPLOAD");
    }
}
