<template>
	<div class="appointment-container layout-pd">
		<el-card shadow="hover">
			<template #header>
				<div class="card-header">
					<span>心理咨询预约</span>
					<el-button type="primary" @click="handleAdd">新增预约</el-button>
				</div>
			</template>

			<!-- 预约列表 -->
			<el-table :data="tableData" border style="width: 100%">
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
				<el-table-column label="操作" width="150" align="center" fixed="right">
					<template #default="scope">
						<el-button
							v-if="scope.row.status === 'pending'"
							type="danger"
							size="small"
							@click="handleCancel(scope.row)"
						>
							取消预约
						</el-button>
						<el-button v-else type="info" size="small" disabled>已处理</el-button>
					</template>
				</el-table-column>
			</el-table>
		</el-card>

		<!-- 新增预约对话框 -->
		<el-dialog
			v-model="dialogVisible"
			title="新增预约"
			width="50%"
			:before-close="handleDialogClose"
		>
			<el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
				<el-form-item label="姓名" prop="name">
					<el-input v-model="formData.name" placeholder="请输入姓名" />
				</el-form-item>
				<el-form-item label="联系电话" prop="phone">
					<el-input v-model="formData.phone" placeholder="请输入联系电话" />
				</el-form-item>
				<el-form-item label="邮箱" prop="email">
					<el-input v-model="formData.email" placeholder="请输入邮箱" />
				</el-form-item>
				<el-form-item label="预约时间" prop="appointmentTime">
					<el-date-picker
						v-model="formData.appointmentTime"
						type="datetime"
						placeholder="选择预约时间"
						format="YYYY-MM-DD HH:mm:ss"
						value-format="YYYY-MM-DD HH:mm:ss"
						style="width: 100%"
					/>
				</el-form-item>
				<el-form-item label="预约原因" prop="reason">
					<el-input
						v-model="formData.reason"
						type="textarea"
						:rows="4"
						placeholder="请简要描述您的需求"
					/>
				</el-form-item>
			</el-form>
			<template #footer>
				<span class="dialog-footer">
					<el-button @click="handleDialogClose">取消</el-button>
					<el-button type="primary" @click="handleSubmit">提交预约</el-button>
				</span>
			</template>
		</el-dialog>
	</div>
</template>

<script setup lang="ts" name="appointment">
import { reactive, ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useAppointmentApi } from '/@/api/appointment';
import { useUserInfo } from '/@/stores/userInfo';
import { storeToRefs } from 'pinia';

const appointmentApi = useAppointmentApi();
const stores = useUserInfo();
const { userInfos } = storeToRefs(stores);

// 表格数据
const tableData = ref<any[]>([]);

// 对话框
const dialogVisible = ref(false);
const formRef = ref();

// 表单数据
const formData = reactive({
	name: '',
	phone: '',
	email: '',
	appointmentTime: '',
	reason: ''
});

// 表单验证规则
const formRules = {
	name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
	phone: [
		{ required: true, message: '请输入联系电话', trigger: 'blur' },
		{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
	],
	email: [
		{ required: true, message: '请输入邮箱', trigger: 'blur' },
		{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
	],
	appointmentTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }],
	reason: [{ required: true, message: '请输入预约原因', trigger: 'blur' }]
};

// 获取当前用户的预约列表
const getUserAppointments = () => {
	appointmentApi
		.getUserAppointments(userInfos.value.userName)
		.then((res) => {
			if (res.code === '0' && res.data) {
				tableData.value = res.data;
			} else {
				ElMessage.error(res.msg || '获取预约列表失败');
			}
		})
		.catch(() => {
			ElMessage.error('获取预约列表失败');
		});
};

// 新增预约
const handleAdd = () => {
	dialogVisible.value = true;
	resetForm();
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
						getUserAppointments();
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

// 提交表单
const handleSubmit = () => {
	formRef.value.validate((valid: boolean) => {
		if (valid) {
			const appointmentData = {
				...formData,
				username: userInfos.value.userName
			};
			appointmentApi
				.saveAppointment(appointmentData)
				.then((res) => {
					if (res.code === '0') {
						ElMessage.success('预约提交成功，请等待确认');
						dialogVisible.value = false;
						getUserAppointments();
					} else {
						ElMessage.error(res.msg || '预约提交失败');
					}
				})
				.catch(() => {
					ElMessage.error('预约提交失败');
				});
		}
	});
};

// 重置表单
const resetForm = () => {
	formRef.value?.resetFields();
};

// 关闭对话框
const handleDialogClose = () => {
	dialogVisible.value = false;
	resetForm();
};

// 页面加载时获取预约列表
onMounted(() => {
	getUserAppointments();
});
</script>

<style scoped lang="scss">
.appointment-container {
	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		font-size: 16px;
		font-weight: bold;
	}
}
</style>
