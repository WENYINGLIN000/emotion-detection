<template>
	<div class="psychological-assessment-container layout-padding">
		<div class="assessment-card">
			<el-card shadow="hover">
				<template #header>
					<div class="card-header">
						<span class="header-title">
							<el-icon class="header-icon"><Document /></el-icon>
							心理测评
						</span>
						<el-tag v-if="showResult" :type="getScoreType(resultScore)" size="large">
							{{ getScoreLabel(resultScore) }}
						</el-tag>
					</div>
				</template>
				<div v-if="!showResult" class="assessment-content">
					<div class="progress-section">
						<div class="progress-info">
							<span>完成进度</span>
							<span class="progress-text">{{ answeredCount }}/{{ questions.length }}</span>
						</div>
						<el-progress 
							:percentage="progressPercentage" 
							:color="progressColor"
							:stroke-width="8"
						/>
					</div>

					<div class="questions-grid">
						<div 
							class="question-container" 
							v-for="(question, index) in questions" 
							:key="index"
							:class="{ 'answered': answers[index] !== 0 }"
						>
							<div class="question-number">Q{{ index + 1 }}</div>
							<div class="question-content">
								<div class="question-text">{{ question.text }}</div>
								<el-radio-group v-model="answers[index]" class="options-group" size="large">
									<el-radio :label="1" class="option">
										<span class="option-label">{{ question.option1 }}</span>
									</el-radio>
									<el-radio :label="2" class="option">
										<span class="option-label">{{ question.option2 }}</span>
									</el-radio>
									<el-radio :label="3" class="option">
										<span class="option-label">{{ question.option3 }}</span>
									</el-radio>
								</el-radio-group>
							</div>
						</div>
					</div>

					<div class="submit-container">
						<el-button 
							type="primary" 
							@click="submitAssessment" 
							class="submit-button"
							:loading="submitting"
							size="large"
						>
							<el-icon class="button-icon"><Check /></el-icon>
							提交测评
						</el-button>
					</div>
				</div>
				<div v-else class="result-container">
					<div class="result-header">
						<div class="result-icon" :class="'result-' + getScoreType(resultScore)">
							<el-icon><TrendCharts /></el-icon>
						</div>
						<div class="result-title">测评结果</div>
					</div>

					<div class="result-score-section">
						<div class="score-circle" :class="'score-' + getScoreType(resultScore)">
							<span class="score-number">{{ resultScore }}</span>
							<span class="score-total">/100</span>
						</div>
						<div class="score-label">{{ getScoreLabel(resultScore) }}</div>
					</div>

					<div class="result-description">
						<div class="description-icon">
							<el-icon><InfoFilled /></el-icon>
						</div>
						<div class="description-text">{{ resultDescription }}</div>
					</div>

					<div class="result-actions">
						<el-button 
							type="primary" 
							@click="resetAssessment" 
							class="retest-button"
							size="large"
						>
							<el-icon class="button-icon"><Refresh /></el-icon>
							重新测评
						</el-button>
						<el-button 
							type="success" 
							@click="showAppointmentDialog = true"
							size="large"
						>
							<el-icon class="button-icon"><Calendar /></el-icon>
							预约咨询师
						</el-button>
					</div>
				</div>
			</el-card>

			<!-- 预约咨询师弹窗 -->
			<el-dialog
				v-model="showAppointmentDialog"
				title="预约专业咨询师"
				width="50%"
				:before-close="() => { showAppointmentDialog = false; appointmentFormRef?.resetFields(); }"
			>
				<el-form :model="appointmentForm" :rules="appointmentRules" ref="appointmentFormRef" label-width="100px">
					<el-form-item label="姓名" prop="name">
						<el-input v-model="appointmentForm.name" placeholder="请输入姓名" />
					</el-form-item>
					<el-form-item label="联系电话" prop="phone">
						<el-input v-model="appointmentForm.phone" placeholder="请输入联系电话" />
					</el-form-item>
					<el-form-item label="邮箱" prop="email">
						<el-input v-model="appointmentForm.email" placeholder="请输入邮箱" />
					</el-form-item>
					<el-form-item label="预约时间" prop="appointmentTime">
						<el-date-picker
							v-model="appointmentForm.appointmentTime"
							type="datetime"
							placeholder="选择预约时间"
							format="YYYY-MM-DD HH:mm:ss"
							value-format="YYYY-MM-DD HH:mm:ss"
							style="width: 100%"
						/>
					</el-form-item>
					<el-form-item label="预约原因" prop="reason">
						<el-input
							v-model="appointmentForm.reason"
							type="textarea"
							:rows="4"
							placeholder="请简要描述您的需求"
						/>
					</el-form-item>
				</el-form>
				<template #footer>
					<span class="dialog-footer">
						<el-button @click="() => { showAppointmentDialog = false; appointmentFormRef?.resetFields(); }">取消</el-button>
						<el-button type="primary" @click="submitAppointment">提交预约</el-button>
					</span>
				</template>
			</el-dialog>
		</div>
	</div>
</template>

<script setup lang="ts" name="psychologicalAssessment">
import { reactive, ref, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Document, Check, TrendCharts, InfoFilled, Refresh, Calendar } from '@element-plus/icons-vue';
import { useAssessApi } from '/@/api/assess';
import request from '/@/utils/request';
import { useUserInfo } from '/@/stores/userInfo';
import { storeToRefs } from 'pinia';

const stores = useUserInfo();
const { userInfos } = storeToRefs(stores);
const assessApi = useAssessApi();

// 测评题目
const questions = [
	{ text: '最近一周，您是否感到情绪低落或沮丧？', option1: '几乎没有', option2: '有时', option3: '经常' },
	{ text: '您是否对以前喜欢的活动失去了兴趣？', option1: '没有', option2: '有一点', option3: '完全失去兴趣' },
	{ text: '您是否经常感到疲劳或缺乏精力？', option1: '很少', option2: '有时', option3: '经常' },
	{ text: '您是否对自己的未来感到悲观？', option1: '乐观', option2: '不确定', option3: '悲观' },
	{ text: '您是否经常感到焦虑或紧张？', option1: '很少', option2: '有时', option3: '经常' },
	{ text: '您是否容易发脾气或感到烦躁？', option1: '不容易', option2: '有时', option3: '经常' },
	{ text: '您是否经常失眠或睡眠质量差？', option1: '睡眠良好', option2: '偶尔失眠', option3: '经常失眠' },
	{ text: '您是否对自己的能力缺乏信心？', option1: '有信心', option2: '有时缺乏', option3: '经常缺乏' },
	{ text: '您是否经常感到孤独或被孤立？', option1: '从不', option2: '有时', option3: '经常' },
	{ text: '您是否觉得生活没有意义？', option1: '有意义', option2: '不确定', option3: '没有意义' }
];

// 用户答案
const answers = reactive<number[]>(new Array(questions.length).fill(0));

// 是否显示结果
const showResult = ref(false);

// 测评结果
const resultScore = ref(0);
const resultDescription = ref('');

// 提交状态
const submitting = ref(false);

// 计算已回答题目数
const answeredCount = computed(() => {
	return answers.filter(answer => answer !== 0).length;
});

// 计算进度百分比
const progressPercentage = computed(() => {
	return Math.round((answeredCount.value / questions.length) * 100);
});

// 进度条颜色
const progressColor = computed(() => {
	const percentage = progressPercentage.value;
	if (percentage < 30) return '#f56c6c';
	if (percentage < 60) return '#e6a23c';
	if (percentage < 100) return '#409eff';
	return '#67c23a';
});

// 获取得分类型
const getScoreType = (score: number) => {
	if (score < 60) return 'success';
	if (score <= 90) return 'warning';
	return 'danger';
};

// 获取得分标签
const getScoreLabel = (score: number) => {
	if (score < 60) return '低风险';
	if (score <= 90) return '中风险';
	return '高风险';
};

// 预约弹窗
const showAppointmentDialog = ref(false);
const appointmentForm = reactive({
	name: '',
	phone: '',
	email: '',
	appointmentTime: '',
	reason: ''
});
const appointmentFormRef = ref();

// 预约表单验证规则
const appointmentRules = {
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

// 提交预约
const submitAppointment = () => {
	appointmentFormRef.value.validate((valid: boolean) => {
		if (valid) {
			request({
				url: '/api/appointment',
				method: 'post',
				data: {
					...appointmentForm,
					username: userInfos.value.userName
				}
			}).then((res) => {
				if (res.code === '0') {
					ElMessage.success('预约提交成功，请等待确认');
					showAppointmentDialog.value = false;
					appointmentFormRef.value.resetFields();
				} else {
					ElMessage.error(res.msg || '预约提交失败');
				}
			}).catch(() => {
				ElMessage.error('预约提交失败');
			});
		}
	});
};

// 提交测评
const submitAssessment = () => {
	// 检查是否所有题目都已回答
	const unanswered = answers.findIndex(answer => answer === 0);
	if (unanswered !== -1) {
		ElMessage.warning(`请回答第${unanswered + 1}题`);
		return;
	}

	submitting.value = true;

	// 计算得分（选项1=0分，选项2=5分，选项3=10分）
	const score = answers.reduce((sum, answer) => sum + (answer - 1) * 5, 0);
	resultScore.value = score;

	// 根据得分生成结果描述
	if (score < 60) {
		resultDescription.value = '您的心理状态良好，请继续保持！';
	} else if (score <= 90) {
		resultDescription.value = '您的心理状态一般，建议适当放松自己，多参加户外活动。';
	} else {
		resultDescription.value = '您的心理状态需要关注，建议寻求专业心理咨询师的帮助。';
	}

	// 保存测评结果
	const assessData = {
		username: userInfos.value.userName,
		grade: score
	};

	assessApi.saveAssess(assessData).then((res) => {
		if (res.code === '0') {
			ElMessage.success('测评提交成功！');
			showResult.value = true;

			// 如果得分>90，显示危机预警弹窗
			if (score > 90) {
				ElMessageBox.alert(
					'您的测评得分较高，这表明您可能正经历一些心理困扰。请不要担心，寻求帮助是勇敢的表现。我们建议您预约专业咨询师进行深入交流。',
					'需要帮助',
					{
						confirmButtonText: '预约咨询师',
						cancelButtonText: '稍后再说',
						type: 'warning',
						showCancelButton: true
					}
				).then(() => {
					// 用户点击预约按钮
					showAppointmentDialog.value = true;
					// 自动填充预约原因
					appointmentForm.reason = '心理测评得分较高，需要专业帮助';
				}).catch(() => {
					// 用户点击稍后再说
				});
			}
		} else {
			ElMessage.error(res.msg || '测评提交失败，请重试');
		}
	}).catch(() => {
		ElMessage.error('测评提交失败，请重试');
	}).finally(() => {
		submitting.value = false;
	});
};

// 重置测评
const resetAssessment = () => {
	// 重置答案
	for (let i = 0; i < answers.length; i++) {
		answers[i] = 0;
	}
	showResult.value = false;
};

// 页面加载时
onMounted(() => {
	// 检查是否已有测评结果
	assessApi.getAssessByUsername(userInfos.value.userName).then((res) => {
		if (res.code === '0' && res.data) {
			resultScore.value = res.data.grade;

			// 根据得分生成结果描述
			if (resultScore.value < 60) {
				resultDescription.value = '您的心理状态良好，请继续保持！';
			} else if (resultScore.value <= 90) {
				resultDescription.value = '您的心理状态一般，建议适当放松自己，多参加户外活动。';
			} else {
				resultDescription.value = '您的心理状态需要关注，建议寻求专业心理咨询师的帮助。';
			}

			showResult.value = true;
		}
	});
});
</script>

<style scoped lang="scss">
.psychological-assessment-container {
	width: 100%;
	padding: 20px;
	min-height: calc(100vh - 120px);
	background: linear-gradient(135deg, #f5f7fa 0%, #e3f2fd 100%);
	overflow-y: auto;

	.assessment-card {
		width: 95%;
		max-width: 1400px;
		margin: 0 auto;

		.card-header {
			display: flex;
			justify-content: space-between;
			align-items: center;

			.header-title {
				display: flex;
				align-items: center;
				gap: 10px;
				font-size: 18px;
				font-weight: bold;
				color: #2196F3;

				.header-icon {
					font-size: 22px;
				}
			}
		}

		.assessment-content {
			.progress-section {
				margin-bottom: 30px;
				padding: 20px;
				background: white;
				border-radius: 8px;
				box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

				.progress-info {
					display: flex;
					justify-content: space-between;
					margin-bottom: 15px;
					font-size: 14px;
					color: #606266;

					.progress-text {
						font-weight: bold;
						color: #2196F3;
					}
				}
			}

			.questions-grid {
				display: grid;
				grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
				gap: 20px;
				margin-bottom: 30px;

				.question-container {
					background: white;
					border-radius: 12px;
					padding: 20px;
					box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
					transition: all 0.3s ease;
					border: 2px solid transparent;

					&:hover {
						transform: translateY(-4px);
						box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
					}

					&.answered {
						border-color: #67c23a;
						background: #f0f9ff;
					}

					.question-number {
						display: inline-block;
						padding: 4px 12px;
						background: #2196F3;
						color: white;
						border-radius: 12px;
						font-size: 12px;
						font-weight: bold;
						margin-bottom: 12px;
					}

					.question-content {
						.question-text {
							font-size: 15px;
							font-weight: 500;
							color: #303133;
							margin-bottom: 16px;
							line-height: 1.6;
						}

						.options-group {
							display: flex;
							flex-direction: column;
							gap: 12px;

							.option {
								margin: 0;
								padding: 10px 15px;
								border-radius: 8px;
								transition: all 0.3s ease;
								border: 1px solid #dcdfe6;

								&:hover {
									background: #f5f7fa;
									border-color: #2196F3;
								}

								.option-label {
									font-size: 14px;
									color: #606266;
								}
							}
						}
					}
				}
			}

			.submit-container {
				margin-top: 30px;
				text-align: center;

				.submit-button {
					background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
					border: none;
					padding: 14px 50px;
					font-size: 16px;
					font-weight: bold;
					border-radius: 24px;
					box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
					transition: all 0.3s ease;

					&:hover {
						transform: translateY(-2px);
						box-shadow: 0 6px 16px rgba(33, 150, 243, 0.4);
					}

					.button-icon {
						margin-right: 8px;
						font-size: 18px;
					}
				}
			}
		}

		.result-container {
			padding: 40px;

			.result-header {
				text-align: center;
				margin-bottom: 30px;

				.result-icon {
					display: inline-flex;
					align-items: center;
					justify-content: center;
					width: 80px;
					height: 80px;
					border-radius: 50%;
					margin-bottom: 20px;
					font-size: 40px;

					&.result-success {
						background: linear-gradient(135deg, #67c23a 0%, #5daf34 100%);
						color: white;
					}

					&.result-warning {
						background: linear-gradient(135deg, #e6a23c 0%, #d9971c 100%);
						color: white;
					}

					&.result-danger {
						background: linear-gradient(135deg, #f56c6c 0%, #f4565b 100%);
						color: white;
					}
				}

				.result-title {
					font-size: 24px;
					font-weight: bold;
					color: #303133;
				}
			}

			.result-score-section {
				text-align: center;
				margin-bottom: 30px;

				.score-circle {
					display: inline-flex;
					align-items: center;
					justify-content: center;
					width: 160px;
					height: 160px;
					border-radius: 50%;
					margin-bottom: 15px;
					position: relative;
					box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);

					&.score-success {
						background: linear-gradient(135deg, #67c23a 0%, #5daf34 100%);
					}

					&.score-warning {
						background: linear-gradient(135deg, #e6a23c 0%, #d9971c 100%);
					}

					&.score-danger {
						background: linear-gradient(135deg, #f56c6c 0%, #f4565b 100%);
					}

					.score-number {
						font-size: 48px;
						font-weight: bold;
						color: white;
						line-height: 1;
					}

					.score-total {
						position: absolute;
						bottom: 30px;
						right: 35px;
						font-size: 18px;
						color: rgba(255, 255, 255, 0.8);
					}
				}

				.score-label {
					font-size: 18px;
					font-weight: bold;
					color: #606266;
				}
			}

			.result-description {
				display: flex;
				align-items: flex-start;
				gap: 15px;
				padding: 20px;
				background: white;
				border-radius: 12px;
				box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
				margin-bottom: 30px;

				.description-icon {
					flex-shrink: 0;
					display: flex;
					align-items: center;
					justify-content: center;
					width: 40px;
					height: 40px;
					background: #2196F3;
					border-radius: 50%;
					color: white;
					font-size: 20px;
				}

				.description-text {
					flex: 1;
					font-size: 15px;
					line-height: 1.8;
					color: #606266;
				}
			}

			.result-actions {
				display: flex;
				justify-content: center;
				gap: 20px;

				.retest-button {
					background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
					border: none;
					padding: 12px 40px;
					font-size: 15px;
					font-weight: bold;
					border-radius: 24px;
					box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
					transition: all 0.3s ease;

					&:hover {
						transform: translateY(-2px);
						box-shadow: 0 6px 16px rgba(33, 150, 243, 0.4);
					}

					.button-icon {
						margin-right: 8px;
						font-size: 16px;
					}
				}

				.el-button--success {
					background: linear-gradient(135deg, #67c23a 0%, #5daf34 100%);
					border: none;
					padding: 12px 40px;
					font-size: 15px;
					font-weight: bold;
					border-radius: 24px;
					box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
					transition: all 0.3s ease;

					&:hover {
						transform: translateY(-2px);
						box-shadow: 0 6px 16px rgba(103, 194, 58, 0.4);
					}

					.button-icon {
						margin-right: 8px;
						font-size: 16px;
					}
				}
			}
		}
	}
}
</style>
