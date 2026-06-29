<template>
	<div class="appointment-manage-container layout-pd">
		<el-card shadow="hover">
			<template #header>
				<div class="card-header">
					<span>预约管理</span>
				</div>
			</template>

			<!-- 搜索区域 -->
			<el-form :inline="true" :model="searchForm" class="search-form">
				<el-form-item label="搜索">
					<el-input v-model="searchForm.search" placeholder="请输入姓名/用户名/电话" clearable />
				</el-form-item>
				<el-form-item label="状态">
					<el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
						<el-option label="待确认" value="pending" />
						<el-option label="已确认" value="confirmed" />
						<el-option label="已完成" value="completed" />
						<el-option label="已取消" value="cancelled" />
					</el-select>
				</el-form-item>
				<el-form-item>
					<el-button type="primary" @click="handleSearch">搜索</el-button>
					<el-button @click="handleReset">重置</el-button>
				</el-form-item>
			</el-form>

			<!-- 预约列表 -->
			<el-table :data="tableData" border style="width: 100%">
				<el-table-column prop="id" label="ID" width="80" align="center" />
				<el-table-column prop="username" label="用户名" width="120" align="center" />
				<el-table-column prop="name" label="姓名" width="120" align="center" />
				<el-table-column prop="phone" label="联系电话" width="150" align="center" />
				<el-table-column prop="email" label="邮箱" width="200" align="center" />
				<el-table-column prop="reason" label="预约原因" min-width="200" show-overflow-tooltip />
				<el-table-column prop="appointmentTime" label="预约时间" width="180" align="center" />
				<el-table-column prop="status" label="状态" width="120" align="center">
					<template #default="scope">
						<el-tag v-if="scope.row.status === 'pending'" type="warning">待确认</el-tag>
						<el-tag v-else-if="scope.row.status === 'confirmed'" type="success">已确认</el-tag>
						<el-tag v-else-if="scope.row.status === 'completed'" type="info">已完成</el-tag>
						<el-tag v-else-if="scope.row.status === 'cancelled'" type="danger">已取消</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="180" align="center" />
				<el-table-column label="操作" width="250" align="center" fixed="right">
					<template #default="scope">
						<el-button
							v-if="scope.row.status === 'pending'"
							type="success"
							size="small"
							@click="handleConfirm(scope.row)"
						>
							确认
						</el-button>
						<el-button
							v-if="scope.row.status === 'confirmed'"
							type="primary"
							size="small"
							@click="handleComplete(scope.row)"
						>
							完成
						</el-button>
						<el-button
							v-if="scope.row.status === 'pending'"
							type="danger"
							size="small"
							@click="handleCancel(scope.row)"
						>
							取消
						</el-button>
						<el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>

			<!-- 分页 -->
			<div class="pagination-container">
				<el-pagination
					v-model:current-page="pagination.pageNum"
					v-model:page-size="pagination.pageSize"
					:page-sizes="[10, 20, 50, 100]"
					:total="pagination.total"
					layout="total, sizes, prev, pager, next, jumper"
					@size-change="handleSizeChange"
					@current-change="handleCurrentChange"
				/>
			</div>
		</el-card>
	</div>
</template>

<script setup lang="ts" name="appointmentManage">
import { reactive, ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useAppointmentApi } from '/@/api/appointment';

const appointmentApi = useAppointmentApi();

// 搜索表单
const searchForm = reactive({
	search: '',
	status: ''
});

// 表格数据
const tableData = ref<any[]>([]);

// 分页
const pagination = reactive({
	pageNum: 1,
	pageSize: 10,
	total: 0
});

// 获取预约列表
const getAppointmentList = () => {
	appointmentApi
		.getAppointmentPage({
			pageNum: pagination.pageNum,
			pageSize: pagination.pageSize,
			search: searchForm.search
		})
		.then((res) => {
			if (res.code === '0' && res.data) {
				let data = res.data.records;
				// 如果选择了状态，进行过滤
				if (searchForm.status) {
					data = data.filter((item: any) => item.status === searchForm.status);
				}
				tableData.value = data;
				pagination.total = searchForm.status ? data.length : res.data.total;
			} else {
				ElMessage.error(res.msg || '获取预约列表失败');
			}
		})
		.catch(() => {
			ElMessage.error('获取预约列表失败');
		});
};

// 搜索
const handleSearch = () => {
	pagination.pageNum = 1;
	getAppointmentList();
};

// 重置
const handleReset = () => {
	searchForm.search = '';
	searchForm.status = '';
	pagination.pageNum = 1;
	getAppointmentList();
};

// 确认预约
const handleConfirm = (row: any) => {
	ElMessageBox.confirm('确定要确认该预约吗？', '提示', {
		confirmButtonText: '确定',
		cancelButtonText: '取消',
		type: 'warning'
	})
		.then(() => {
			appointmentApi
				.updateStatus({ id: row.id, status: 'confirmed' })
				.then((res) => {
					if (res.code === '0') {
						ElMessage.success('预约已确认');
						getAppointmentList();
					} else {
						ElMessage.error(res.msg || '操作失败');
					}
				})
				.catch(() => {
					ElMessage.error('操作失败');
				});
		})
		.catch(() => {});
};

// 完成预约
const handleComplete = (row: any) => {
	ElMessageBox.confirm('确定要标记该预约为已完成吗？', '提示', {
		confirmButtonText: '确定',
		cancelButtonText: '取消',
		type: 'warning'
	})
		.then(() => {
			appointmentApi
				.updateStatus({ id: row.id, status: 'completed' })
				.then((res) => {
					if (res.code === '0') {
						ElMessage.success('预约已完成');
						getAppointmentList();
					} else {
						ElMessage.error(res.msg || '操作失败');
					}
				})
				.catch(() => {
					ElMessage.error('操作失败');
				});
		})
		.catch(() => {});
};

// 取消预约
const handleCancel = (row: any) => {
	ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
		confirmButtonText: '确定',
		cancelButtonText: '取消',
		type: 'warning'
	})
		.then(() => {
			appointmentApi
				.cancelAppointment(row.id)
				.then((res) => {
					if (res.code === '0') {
						ElMessage.success('预约已取消');
						getAppointmentList();
					} else {
						ElMessage.error(res.msg || '取消失败');
					}
				})
				.catch(() => {
					ElMessage.error('取消失败');
				});
		})
		.catch(() => {});
};

// 删除预约
const handleDelete = (row: any) => {
	ElMessageBox.confirm('确定要删除该预约吗？', '提示', {
		confirmButtonText: '确定',
		cancelButtonText: '取消',
		type: 'warning'
	})
		.then(() => {
			appointmentApi
				.deleteAppointment(row.id)
				.then((res) => {
					if (res.code === '0') {
						ElMessage.success('删除成功');
						getAppointmentList();
					} else {
						ElMessage.error(res.msg || '删除失败');
					}
				})
				.catch(() => {
					ElMessage.error('删除失败');
				});
		})
		.catch(() => {});
};

// 分页大小改变
const handleSizeChange = (val: number) => {
	pagination.pageSize = val;
	getAppointmentList();
};

// 当前页改变
const handleCurrentChange = (val: number) => {
	pagination.pageNum = val;
	getAppointmentList();
};

// 页面加载时获取预约列表
onMounted(() => {
	getAppointmentList();
});
</script>

<style scoped lang="scss">
.appointment-manage-container {
	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		font-size: 16px;
		font-weight: bold;
	}

	.search-form {
		margin-bottom: 20px;
	}

	.pagination-container {
		margin-top: 20px;
		display: flex;
		justify-content: flex-end;
	}
}
</style>
