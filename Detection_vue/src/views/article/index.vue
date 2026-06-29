<template>
	<div class="article-container layout-pd">
		<div class="article-header">
			<h2 class="article-title">心理文章</h2>
			<p class="article-subtitle">探索心理健康，提升生活品质</p>
		</div>

		<div class="article-list">
			<div class="article-card" v-for="article in articleList" :key="article.id">
				<div class="article-image" v-if="article.imageUrl">
					<img :src="article.imageUrl" :alt="article.title" />
				</div>
				<div class="article-content">
					<h3 class="article-card-title">{{ article.title }}</h3>
					<div class="article-card-time">{{ formatDate(article.createTime) }}</div>
					<div class="article-card-desc">{{ article.content }}</div>
					<el-button type="primary" size="small" @click="viewArticle(article.id)">阅读更多</el-button>
				</div>
			</div>
		</div>

		<!-- 文章详情对话框 -->
		<el-dialog v-model="dialogVisible" :title="currentArticle.title" width="60%" top="5vh">
			<div class="article-detail">
				<div class="article-detail-image" v-if="currentArticle.imageUrl">
					<img :src="currentArticle.imageUrl" :alt="currentArticle.title" />
				</div>
				<div class="article-detail-content">
					<div class="article-detail-time">发布时间：{{ formatDate(currentArticle.createTime) }}</div>
					<div class="article-detail-text" v-html="currentArticle.content"></div>
				</div>
			</div>
		</el-dialog>
	</div>
</template>

<script setup lang="ts" name="article">
import { reactive, ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useArticleApi } from '/@/api/article';

const articleApi = useArticleApi();

// 文章列表
const articleList = ref<any[]>([]);

// 对话框显示状态
const dialogVisible = ref(false);

// 当前查看的文章
const currentArticle = reactive({
	id: 0,
	title: '',
	content: '',
	imageUrl: '',
	createTime: ''
});

// 获取所有文章
const getAllArticles = () => {
	articleApi.getAllArticles().then((res) => {
		if (res.code === '0' && res.data) {
			articleList.value = res.data;
		} else {
			ElMessage.error(res.msg || '获取文章列表失败');
		}
	}).catch(() => {
		ElMessage.error('获取文章列表失败');
	});
};

// 查看文章详情
const viewArticle = (id: number) => {
	articleApi.getArticleById(id).then((res) => {
		if (res.code === '0' && res.data) {
			Object.assign(currentArticle, res.data);
			dialogVisible.value = true;
		} else {
			ElMessage.error(res.msg || '获取文章详情失败');
		}
	}).catch(() => {
		ElMessage.error('获取文章详情失败');
	});
};

// 格式化日期
const formatDate = (dateStr: string) => {
	if (!dateStr) return '';
	const date = new Date(dateStr);
	const year = date.getFullYear();
	const month = String(date.getMonth() + 1).padStart(2, '0');
	const day = String(date.getDate()).padStart(2, '0');
	return `${year}-${month}-${day}`;
};

// 页面加载时获取文章列表
onMounted(() => {
	getAllArticles();
});
</script>

<style scoped lang="scss">
.article-container {
	.article-header {
		text-align: center;
		margin-bottom: 30px;
		padding: 30px 20px;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		border-radius: 8px;
		color: white;

		.article-title {
			font-size: 28px;
			font-weight: bold;
			margin: 0 0 10px 0;
		}

		.article-subtitle {
			font-size: 16px;
			margin: 0;
			opacity: 0.9;
		}
	}

	.article-list {
		display: grid;
		grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
		gap: 20px;

		.article-card {
			background: #fff;
			border-radius: 8px;
			overflow: hidden;
			box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
			transition: all 0.3s;

			&:hover {
				transform: translateY(-5px);
				box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
			}

			.article-image {
				width: 100%;
				height: 200px;
				overflow: hidden;

				img {
					width: 100%;
					height: 100%;
					object-fit: cover;
					transition: transform 0.3s;

					&:hover {
						transform: scale(1.05);
					}
				}
			}

			.article-content {
				padding: 20px;

				.article-card-title {
					font-size: 18px;
					font-weight: bold;
					margin: 0 0 10px 0;
					color: #333;
				}

				.article-card-time {
					font-size: 12px;
					color: #999;
					margin-bottom: 10px;
				}

				.article-card-desc {
					font-size: 14px;
					color: #666;
					line-height: 1.6;
					margin-bottom: 15px;
					display: -webkit-box;
					-webkit-line-clamp: 3;
					-webkit-box-orient: vertical;
					overflow: hidden;
				}
			}
		}
	}
}

.article-detail {
	.article-detail-image {
		width: 100%;
		margin-bottom: 20px;
		border-radius: 8px;
		overflow: hidden;

		img {
			width: 100%;
			height: auto;
			display: block;
		}
	}

	.article-detail-content {
		.article-detail-time {
			font-size: 14px;
			color: #999;
			margin-bottom: 20px;
			padding-bottom: 15px;
			border-bottom: 1px solid #eee;
		}

		.article-detail-text {
			font-size: 16px;
			line-height: 1.8;
			color: #333;

			:deep(p) {
				margin-bottom: 15px;
			}

			:deep(img) {
				max-width: 100%;
				height: auto;
				margin: 15px 0;
			}
		}
	}
}
</style>
