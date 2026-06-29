import request from '/@/utils/request';

/**
 * 预约api接口集合
 * @method getAllAppointments 获取所有预约（管理员）
 * @method getUserAppointments 获取当前用户的预约
 * @method getAppointmentById 根据ID获取预约详情
 * @method saveAppointment 新增预约
 * @method updateAppointment 更新预约
 * @method updateStatus 更新预约状态
 * @method cancelAppointment 取消预约
 * @method deleteAppointment 删除预约
 * @method getAppointmentPage 分页查询预约列表
 */
export function useAppointmentApi() {
	return {
		getAllAppointments: (params: object) => {
			return request({
				url: '/api/appointment',
				method: 'get',
				params,
			});
		},
		getUserAppointments: (username: string) => {
			return request({
				url: '/api/appointment/user/' + username,
				method: 'get',
			});
		},
		getAppointmentById: (id: number) => {
			return request({
				url: '/api/appointment/' + id,
				method: 'get',
			});
		},
		saveAppointment: (data: object) => {
			return request({
				url: '/api/appointment',
				method: 'post',
				data,
			});
		},
		updateAppointment: (data: object) => {
			return request({
				url: '/api/appointment/update',
				method: 'post',
				data,
			});
		},
		updateStatus: (data: object) => {
			return request({
				url: '/api/appointment/status',
				method: 'post',
				data,
			});
		},
		cancelAppointment: (id: number) => {
			return request({
				url: '/api/appointment/cancel/' + id,
				method: 'post',
			});
		},
		deleteAppointment: (id: number) => {
			return request({
				url: '/api/appointment/' + id,
				method: 'delete',
			});
		},
		getAppointmentPage: (params: object) => {
			return request({
				url: '/api/appointment',
				method: 'get',
				params,
			});
		},
	};
}
