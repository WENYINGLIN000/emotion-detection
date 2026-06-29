<template>
	<div class="assessment-manage-container layout-padding">
		<div class="assessment-manage-padding layout-padding-auto layout-padding-view">
			<div class="assessment-search mb15">
				<el-input v-model="state.tableData.param.search" size="default" placeholder="请输入用户名" style="max-width: 180px;"> </el-input>
				<el-button size="default" type="primary" class="search-button" style="margin-left: 10px;" @click="getTableData()">
					<el-icon>
						<ele-Search />
					</el-icon>
					查询
				</el-button>
			</div>
			<el-table :data="state.tableData.data" v-loading="state.tableData.loading" style="width: 100%">
				<el-table-column prop="num" label="序号" width="80" align="center" />
				<el-table-column prop="username" label="用户名" show-overflow-tooltip align="center"></el-table-column>
				<el-table-column prop="grade" label="心理压力得分" width="120" align="center">
					<template #default="scope">
						<span :class="getScoreClass(scope.row.grade)">{{ scope.row.grade }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="time" label="测评时间" show-overflow-tooltip align="center"></el-table-column>
				<el-table-column prop="status" label="心理状态" width="120" align="center">
					<template #default="scope">
						<el-tag :type="getStatusType(scope.row.grade)">{{ getStatusText(scope.row.grade) }}</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="150">
					<template #default="scope">
						<el-button size="small" text type="primary" @click="onRowDel(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>
			<el-pagination
				@size-change="onHandleSizeChange"
				@current-change="onHandleCurrentChange"
				class="mt15"
				:pager-count="5"
				:page-sizes="[10, 20, 30]"
				v-model:current-page="state.tableData.param.pageNum"
				background
				v-model:page-size="state.tableData.param.pageSize"
				layout="total, sizes, prev, pager, next, jumper"
				:total="state.tableData.total"
			>
			</el-pagination>
		</div>
	</div>
</template>

<script setup lang="ts" name="assessmentManage">
import { reactive, onMounted } from 'vue';
import { ElMessageBox, ElMessage } from 'element-plus';
import { useAssessApi } from '/@/api/assess';

const assessApi = useAssessApi();

// 定义变量内容
const state = reactive({
	tableData: {
		data: [] as any,
		total: 0,
		loading: false,
		param: {
			search: '',
			pageNum: 1,
			pageSize: 10,
		},
	},
});

// 获取得分样式类
const getScoreClass = (score: number) => {
	if (score < 60) return 'score-good';
	if (score <= 90) return 'score-average';
	return 'score-poor';
};

// 获取状态类型
const getStatusType = (score: number) => {
	if (score < 60) return 'success';
	if (score <= 90) return 'warning';
	return 'danger';
};

// 获取状态文本
const getStatusText = (score: number) => {
	if (score < 60) return '良好';
	if (score <= 90) return '一般';
	return '重点关注';
};

// 获取表格数据
const getTableData = () => {
	state.tableData.loading = true;
	assessApi
		.getAllAssess(state.tableData.param)
		.then((res) => {
			if (res.code === '0') {
				state.tableData.data = [];
				setTimeout(() => {
					state.tableData.loading = false;
				}, 500);
				for (let i = 0; i < res.data.records.length; i++) {
					state.tableData.data[i] = res.data.records[i];
					state.tableData.data[i]['num'] = i + 1;
				}
				state.tableData.total = res.data.total;
			} else {
				ElMessage({
					type: 'error',
					message: res.msg,
				});
			}
		});
};

// 删除测评记录
const onRowDel = (row: any) => {
	ElMessageBox.confirm(`此操作将永久删除该测评记录，是否继续?`, '提示', {
		confirmButtonText: '确认',
		cancelButtonText: '取消',
		type: 'warning',
	})
		.then(() => {
			// 调用后端删除接口
			assessApi.deleteAssess(row.id).then((res) => {
				if (res.code === '0') {
					ElMessage({
						type: 'success',
						message: '删除成功！',
					});
					setTimeout(() => {
						getTableData();
					}, 500);
				} else {
					ElMessage({
						type: 'error',
						message: res.msg || '删除失败，请重试',
					});
				}
			}).catch(() => {
				ElMessage({
					type: 'error',
					message: '删除失败，请重试',
				});
			});
		})
		.catch(() => {});
};

// 分页改变
const onHandleSizeChange = (val: number) => {
	state.tableData.param.pageSize = val;
	getTableData();
};

// 分页改变
const onHandleCurrentChange = (val: number) => {
	state.tableData.param.pageNum = val;
	getTableData();
};

// 页面加载时
onMounted(() => {
	getTableData();
});
</script>

<style scoped lang="scss">
.search-button {
    background: #2196F3;
    border-color: #2196F3;
    &:hover {
        background: #1565C0;
        border-color: #1565C0;
    }
}

.score-good {
	color: #67C23A;
	font-weight: bold;
}

.score-average {
	color: #E6A23C;
	font-weight: bold;
}

.score-poor {
	color: #F56C6C;
	font-weight: bold;
}

.assessment-manage-container {
	.assessment-manage-padding {
		padding: 15px;
		.el-table {
			flex: 1;
		}
	}
}
</style>
