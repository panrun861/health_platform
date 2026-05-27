<template>
  <div class="about-container">
    <!-- 返回主页按钮样式优化 -->
    <div class="back-home">
      <el-button text @click="$router.push('/')" class="back-button">
        <el-icon class="back-icon"><ArrowLeft /></el-icon>
        返回主页
      </el-button>
    </div>

    <!-- 页面标题样式优化 -->
    <div class="page-header">
      <h1>关于我们</h1>
      <div class="header-decoration">
        <span></span>
        <span></span>
        <span></span>
      </div>
    </div>

    <!-- 团队愿景 -->
    <section class="vision-section">
      <div class="content-wrapper">
        <h2>研究愿景</h2>
        <p class="vision-text">
          我们致力于通过人工智能和深度学习技术，推进医学影像分割领域的前沿研究，
          为临床医学诊断和治疗提供更精准、高效的辅助工具，提升医疗服务质量。
        </p>
      </div>
    </section>

    <!-- 研究方向 -->
    <section class="research-section">
      <div class="content-wrapper">
        <h2>研究方向</h2>
        <div class="research-areas">
          <div class="research-card">
            <el-icon class="research-icon"><PieChart /></el-icon>
            <h3>医学影像分割</h3>
            <p>开发先进的深度学习模型，实现对多模态医学影像的精准分割</p>
          </div>

          <div class="research-card">
            <el-icon class="research-icon"><Monitor /></el-icon>
            <h3>诊断辅助系统</h3>
            <p>构建基于分割结果的智能诊断系统，为医生提供决策支持</p>
          </div>

          <div class="research-card">
            <el-icon class="research-icon"><DataAnalysis /></el-icon>
            <h3>数据挖掘与分析</h3>
            <p>从医学影像大数据中提取有价值的临床信息和模式</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 团队成员 -->
    <section class="team-section">
      <div class="content-wrapper">
        <h2>团队成员</h2>
        <div class="team-members">
          <div class="member-card" v-for="member in teamMembers" :key="member.id">
            <div
              class="member-avatar"
              :style="{ backgroundImage: `url(${member.avatar})` }"
            ></div>
            <h3>{{ member.name }}</h3>
            <p class="member-title">{{ member.title }}</p>
            <p class="member-description">{{ member.description }}</p>
            <div class="member-tags">
              <el-tag v-for="(tag, index) in member.tags" :key="index" size="small">{{
                tag
              }}</el-tag>
            </div>
          </div>
        </div>
      </div>
    </section>

<!-- 研究成果 -->
<section class="publications-section">
  <div class="content-wrapper">
    <h2>研究成果</h2>
    <div class="publications">
      <div class="publication-item" v-for="pub in publications" :key="pub.id">
        <div class="publication-year-badge">{{ pub.year }}</div>
        <div class="publication-content">
          <h3>{{ pub.title }}</h3>
          <p class="publication-authors">{{ pub.authors }}</p>
          <p class="publication-journal">{{ pub.journal }}</p>
          <div class="publication-meta">
            <div class="publication-tags">
              <el-tag size="small" effect="light">{{ pub.category || "影像分割" }}</el-tag>
            </div>
            <div class="publication-links">
              <el-button type="primary" link size="small" @click="openLink(pub.doi)">
                <el-icon class="link-icon"><Document /></el-icon>DOI
              </el-button>
              <el-button type="success" link size="small" @click="openLink(pub.url)" v-if="pub.url">
                <el-icon class="link-icon"><Reading /></el-icon>全文
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</section>

    <!-- 合作伙伴 -->
    <section class="partners-section">
      <div class="content-wrapper">
        <h2>合作伙伴</h2>
        <div class="partners">
          <div class="partner-logo" v-for="(partner, index) in partners" :key="index">
            <img :src="partner.logo" :alt="partner.name" />
          </div>
        </div>
      </div>
    </section>

    <!-- 联系我们 -->
    <section class="contact-section">
      <div class="content-wrapper">
        <h2>联系我们</h2>
        <div class="contact-info">
          <div class="contact-item">
            <el-icon><Location /></el-icon>
            <span>中国江苏省无锡市滨湖区蠡湖大道1800号</span>
          </div>
          <div class="contact-item">
            <el-icon><Message /></el-icon>
            <span>AI4Health@proton.me</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from "vue";
import {
  PieChart,
  Monitor,
  DataAnalysis,
  Location,
  Message,
  ArrowLeft,
  Document,   
  Reading     
} from "@element-plus/icons-vue";
// 团队成员数据
const teamMembers = ref([
  {
    id: 1,
    name: "邓赵红",
    title: "教授",
    // 修改图片路径，不要以斜杠开头
    avatar: "images/about/professor-deng.jpg",
    description: "工学博士，教授、博导。近年来在IEEE/ACM Trans系列、Bioinformatics、Briefings in Bioinformatics、AAAI、MICCAI等领域重要期刊/会议发表论文200余篇",
    tags: ["可信/可解释/不确定性人工智能", "生物信息学", "健康和医疗辅助诊断"],
  },
  {
    id: 2,
    name: "马景润",
    title: "博士",
    avatar: "images/about/doctor-ma.png",
    description: "计算机科学博士，擅长多模态医学影像融合与分割，主持多项国家级科研项目",
    tags: ["影像分割", "多模态融合", "计算机辅助诊断"],
  },
  {
    id: 3,
    name: "黄德楠",
    title: "博士",
    avatar: "images/about/doctor-huang.png",
    description: "一个很酷的博士。",
    tags: ["影像分割", "因果分析", "计算机辅助诊断"],
  },
]);

// 研究成果数据
const publications = ref([
  {
    id: 1,
    title: "Large-scale pancreatic cancer detection via non-contrast CT and deep learning",
    authors: "K Cao, Y Xia, J Yao, X Han, L Lambert 等",
    journal: "Nature Medicine",
    year: "2023",
    doi: "https://doi.org/10.1038/s41591-023-02640-w",
    url: "https://www.nature.com/articles/s41591-023-02640-w",
  },
  {
    id: 2,
    title: "Pancreatic Cancer Detection on CT Scans with Deep Learning: A Nationwide Population-based Study",
    authors: "Po-Ting Chen*, Tinghui Wu*, Pochuan Wang, 等",
    journal: "Radiology",
    year: "2022",
    doi: "https://doi.org/10.1148/radiol.220152",
    url: "https://pubs.rsna.org/doi/10.1148/radiol.220152",
  },
  {
    id: 3,
    title: "A causality-inspired generalized model for automated pancreatic cancer diagnosis",
    authors: "J Qu, X Xiao, X Wei, X Qian 等",
    journal: "Medical Image Analysis",
    year: "2024",
    doi: "https://doi.org/10.1016/j.media.2024.103154",
    url: "https://www.sciencedirect.com/science/article/abs/pii/S1361841524000793",
  },
]);

// 合作伙伴
const partners = ref([
  // 修改图片路径
  { name: "某大学医学院", logo: "images/partner01.png" },
  { name: "某医院", logo: "images/partner01.png" },
  { name: "某研究所", logo: "images/partner01.png" },
  { name: "某科技公司", logo: "images/partner01.png" },
]);

// 打开外部链接
const openLink = (url) => {
  window.open(url, "_blank");
};
</script>

<style scoped>
/* 整体容器样式优化 */
.about-container {
  padding: 40px 24px;
  max-width: 1200px;
  margin: 0 auto;
  position: relative;
  background: #ffffff;
}

/* 返回按钮样式现代化 - 修改悬停效果使文字更清晰 */
.back-home {
  position: fixed;
  top: 24px;
  left: 24px;
  z-index: 100;
}

.back-button {
  display: flex;
  align-items: center;
  font-size: 15px;
  padding: 12px 20px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  color: var(--el-color-primary); /* 确保默认状态下文字颜色为主题色 */
}


.back-icon {
  margin-right: 6px;
  font-size: 18px;
}

/* 页面标题样式优化 */
.page-header {
  text-align: center;
  margin: 60px 0 80px;
}

.page-header h1 {
  font-size: 42px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
  letter-spacing: 1px;
}

.header-decoration {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.header-decoration span {
  display: inline-block;
  height: 4px;
  border-radius: 2px;
}

.header-decoration span:nth-child(1) {
  width: 20px;
  background: var(--el-color-primary);
  opacity: 0.3;
}

.header-decoration span:nth-child(2) {
  width: 40px;
  background: var(--el-color-primary);
  opacity: 0.6;
}

.header-decoration span:nth-child(3) {
  width: 20px;
  background: var(--el-color-primary);
  opacity: 0.3;
}

.content-wrapper {
  max-width: 1000px;
  margin: 0 auto;
}

section {
  margin-bottom: 80px;
}

h2 {
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 30px;
  text-align: center;
}

/* 愿景部分 */
.vision-text {
  font-size: 18px;
  line-height: 1.8;
  text-align: center;
  color: var(--text-secondary);
  max-width: 800px;
  margin: 0 auto;
}

/* 研究方向 */
.research-areas {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
  justify-content: center;
}

.research-card {
  flex: 1;
  min-width: 280px;
  max-width: 320px;
  padding: 32px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  text-align: center;
  transition: all 0.4s ease;
}

.research-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.1);
}

.research-icon {
  font-size: 40px;
  color: var(--el-color-primary);
  margin-bottom: 24px;
  transition: transform 0.3s ease;
}

.research-card:hover .research-icon {
  transform: scale(1.1);
}

.research-card h3 {
  font-size: 20px;
  margin-bottom: 15px;
  color: var(--text-primary);
}

.research-card p {
  color: var(--text-secondary);
  line-height: 1.6;
}

/* 团队成员 */
.team-members {
  display: flex;
  flex-wrap: wrap;
  gap: 40px;
  justify-content: center;
}

.member-card {
  flex: 1;
  min-width: 280px;
  max-width: 300px;
  background: #ffffff;
  border-radius: 16px;
  padding: 32px 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  text-align: center;
  transition: all 0.4s ease;
}

.member-avatar {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  background-size: cover;
  background-position: center;
  margin: 0 auto 20px;
  border: 4px solid rgba(var(--el-color-primary-rgb), 0.1);
  transition: all 0.3s ease;
}

.member-card:hover .member-avatar {
  border-color: var(--el-color-primary);
  transform: scale(1.05);
}

.member-card h3 {
  font-size: 20px;
  margin-bottom: 5px;
  color: var(--text-primary);
}

.member-title {
  color: var(--primary-color);
  font-weight: 500;
  margin-bottom: 15px;
}

.member-description {
  color: var(--text-secondary);
  margin-bottom: 15px;
  font-size: 14px;
  line-height: 1.6;
}

.member-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

/* 研究成果 - 改进版 */
.publications-section {
  background-color: #ffffff;
  padding: 60px 0;
  border-radius: 24px;
  margin: 80px 0;
}

.publications {
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.publication-item {
  display: flex;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.05);
  transition: all 0.4s ease;
  overflow: hidden;
  position: relative;
}

.publication-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.09);
}

.publication-year-badge {
  background: var(--el-color-primary);
  color: white;
  font-weight: 600;
  padding: 12px 16px;
  min-width: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.publication-content {
  padding: 28px;
  flex: 1;
}

.publication-item h3 {
  font-size: 20px;
  margin-bottom: 12px;
  color: var(--text-primary);
  font-weight: 600;
  line-height: 1.4;
}

.publication-authors {
  color: var(--text-secondary);
  margin-bottom: 10px;
  font-style: italic;
  font-size: 15px;
}

.publication-journal {
  color: var(--el-color-primary);
  font-weight: 500;
  margin-bottom: 16px;
  font-size: 16px;
}

.publication-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.publication-tags {
  display: flex;
  gap: 8px;
}

.publication-links {
  display: flex;
  gap: 16px;
  align-items: center;
}

.link-icon {
  margin-right: 4px;
  font-size: 16px;
}

/* 合作伙伴 */
.partners {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 32px;
  padding: 20px;
}

.partner-logo {
  background: #ffffff;
  padding: 32px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  display: flex;           /* 添加 flex 布局 */
  align-items: center;     /* 垂直居中 */
  justify-content: center; /* 水平居中 */
  min-height: 160px;      /* 设置最小高度确保一致性 */
}

.partner-logo:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.partner-logo:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.partner-logo img {
  max-height: 120px;
  max-width: 160px;
  object-fit: contain;
  display: block;    /* 移除图片下方可能的空隙 */
}

/* 联系我们 */
.contact-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
  align-items: center;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  color: var(--text-secondary);
}

.contact-item .el-icon {
  color: var(--primary-color);
  font-size: 20px;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .research-card {
    flex: 1 1 100%;
  }

  .team-members {
    flex-direction: column;
    align-items: center;
  }

  .member-card {
    flex: none;
    width: 100%;
    max-width: 100%;
  }

  .page-header h1 {
    font-size: 32px;
  }

  h2 {
    font-size: 24px;
  }

  .research-card,
  .member-card,
  .publication-item {
    padding: 24px 20px;
  }
  
  .partner-logo img {
    max-height: 60px;
  }

  .publication-item {
    flex-direction: column;
  }
  
  .publication-year-badge {
    position: absolute;
    top: 16px;
    right: 16px;
    border-radius: 8px;
    padding: 6px 12px;
    min-width: auto;
  }
  
  .publication-content {
    padding: 24px;
    padding-top: 48px;
  }
  
  .publication-meta {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .publication-links {
    margin-top: 12px;
  }
}
</style>
