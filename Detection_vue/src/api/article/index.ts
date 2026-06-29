import request from '/@/utils/request';

/**
 * 心理文章api接口集合
 * @method getAllArticles 获取所有文章
 * @method getArticleById 根据ID获取文章详情
 * @method saveArticle 新增文章
 * @method updateArticle 更新文章
 * @method deleteArticle 删除文章
 * @method getArticlePage 分页查询文章列表
 */
export function useArticleApi() {
	return {
		getAllArticles: () => {
			return request({
				url: '/api/article/all',
				method: 'get',
			});
		},
		getArticleById: (id: number) => {
			return request({
				url: '/api/article/' + id,
				method: 'get',
			});
		},
		saveArticle: (data: object) => {
			return request({
				url: '/api/article',
				method: 'post',
				data,
			});
		},
		updateArticle: (data: object) => {
			return request({
				url: '/api/article/update',
				method: 'post',
				data,
			});
		},
		deleteArticle: (id: number) => {
			return request({
				url: '/api/article/' + id,
				method: 'delete',
			});
		},
		getArticlePage: (params: object) => {
			return request({
				url: '/api/article',
				method: 'get',
				params,
			});
		},
	};
}
