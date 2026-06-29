import request from '/@/utils/request';

/**
 * 心理测评api接口集合
 * @method getAssessByUsername 根据用户名获取测评分数
 * @method saveAssess 保存测评分数
 * @method getAllAssess 获取所有用户的测评分数（管理员）
 */
export function useAssessApi() {
	return {
		getAssessByUsername: (username: string) => {
			return request({
				url: '/api/assess/' + username,
				method: 'get',
			});
		},
		saveAssess: (data: object) => {
			return request({
				url: '/api/assess',
				method: 'post',
				data,
			});
		},
		getAllAssess: (params: object) => {
			return request({
				url: '/api/assess',
				method: 'get',
				params,
			});
		},
		deleteAssess: (id: number) => {
			return request({
				url: '/api/assess/' + id,
				method: 'delete',
			});
		},
	};
}
