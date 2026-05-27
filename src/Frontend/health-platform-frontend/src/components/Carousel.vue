<template>
  <div class="carousel-wrapper">
    <div class="carousel-container">
      <swiper
        :modules="modules"
        :slides-per-view="1"
        :space-between="0"
        :autoplay="{
          delay: 3000,
          disableOnInteraction: false,
        }"
        :pagination="{
          clickable: true,
          type: 'progressbar',
        }"
        :navigation="true"
        @swiper="onSwiper"
        @slideChange="onSlideChange"
        class="swiper-container"
      >
        <swiper-slide
          v-for="item in items"
          :key="item.id"
          class="carousel-slide"
        >
          <div class="carousel-content">
            <img :src="item.imageUrl" :alt="item.title" loading="lazy" />
            <div class="carousel-text">
              <h2>{{ item.title }}</h2>
              <p>{{ item.description }}</p>
              <el-button type="primary" size="large" @click="learnMore(item)">
                了解更多
              </el-button>
            </div>
          </div>
        </swiper-slide>
      </swiper>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { Swiper, SwiperSlide } from "swiper/vue";
import { Autoplay, Pagination, Navigation } from "swiper/modules";
import "swiper/css";
import "swiper/css/pagination";
import "swiper/css/navigation";

const router = useRouter();

// 定义props
const props = defineProps({
  items: {
    type: Array,
    required: true,
    validator(value) {
      return value.every(
        (item) =>
          typeof item.id === "number" &&
          typeof item.title === "string" &&
          typeof item.description === "string" &&
          typeof item.imageUrl === "string"
      );
    },
  },
});

const modules = [Autoplay, Pagination, Navigation];

// Swiper实例
const onSwiper = (swiper) => {
  console.log("Swiper实例:", swiper);
};

// 轮播图切换事件
const onSlideChange = () => {
  console.log("轮播图切换");
};

// 了解更多按钮点击事件
const learnMore = (item) => {
  const isLoggedIn = localStorage.getItem("token");
  if (!isLoggedIn) {
    router.push("/login");
    return;
  }
  // 跳转到当前 item 的 link
  if (item && item.link) {
    router.push(item.link);
  } else {
    router.push("/features");
  }
};
</script>

<style scoped>
.carousel-wrapper {
  width: 100%;
  height: 100%;
  background-color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-container {
  width: 100%;
  height: 95%;
  position: relative;
  overflow: hidden;
  border-radius: 15px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.swiper-container {
  width: 100%;
  height: 100%;
}

.carousel-slide {
  width: 100%;
  height: 100%;
}

.carousel-content {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
}

.carousel-content img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  position: absolute;
  top: 0;
  left: 0;
  z-index: 1;
  border-radius: 16px;
}

.carousel-text {
  position: absolute;
  z-index: 2;
  left: 8%;
  top: 50%;
  transform: translateY(-50%);
  max-width: 70%;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  padding-right: 10px;
}

.carousel-text h2 {
  font-size: 38px;
  margin-bottom: 16px;
}

.carousel-text p {
  font-size: 18px;
  margin-bottom: 24px;
  opacity: 0.9;
}

:deep(.swiper-pagination-progressbar) {
  bottom: 0 !important;
  top: auto !important;
  height: 4px !important;
  background: rgba(255, 255, 255, 0.3);
}

:deep(.swiper-pagination-progressbar-fill) {
  background: var(--primary-color) !important;
}

:deep(.swiper-button-next),
:deep(.swiper-button-prev) {
  color: white;
  background: rgba(0, 0, 0, 0.3);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  transition: all 0.3s;
}

:deep(.swiper-button-next:hover),
:deep(.swiper-button-prev:hover) {
  background: rgba(0, 0, 0, 0.5);
}

:deep(.swiper-button-next:after),
:deep(.swiper-button-prev:after) {
  font-size: 18px;
}
</style>
