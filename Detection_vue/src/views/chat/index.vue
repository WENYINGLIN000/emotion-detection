<template>
	<div class="chat-container layout-pd">
		<el-card shadow="hover">
			<template #header>
				<div class="card-header">
					<div class="header-left">
						<el-avatar :size="40" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
						<div class="ai-info">
							<div class="ai-name">AI心理咨询师</div>
							<div class="ai-status">在线</div>
						</div>
					</div>
					<el-button type="primary" @click="clearChat" :icon="Delete">清空对话</el-button>
				</div>
			</template>

			<!-- 聊天消息区域 -->
			<div class="chat-messages" ref="messagesContainer">
				<div
					v-for="(message, index) in messages"
					:key="index"
					:class="['message-item', message.role === 'user' ? 'user-message' : 'ai-message']"
				>
					<el-avatar
						:size="40"
						:src="message.role === 'user' ? userAvatar : aiAvatar"
						class="message-avatar"
					/>
					<div class="message-content">
						<div class="message-text">{{ message.content }}</div>
						<div class="message-time">{{ formatTime(message.time) }}</div>
					</div>
				</div>
				<div v-if="loading" class="message-item ai-message">
					<el-avatar :size="40" :src="aiAvatar" class="message-avatar" />
					<div class="message-content">
						<div class="message-text typing">
							<span></span>
							<span></span>
							<span></span>
						</div>
					</div>
				</div>
			</div>

			<!-- 快捷回复 -->
			<div class="quick-replies">
				<el-tag
					v-for="(reply, index) in quickReplies"
					:key="index"
					class="quick-reply-tag"
					@click="sendQuickReply(reply)"
					effect="plain"
				>
					{{ reply }}
				</el-tag>
			</div>

			<!-- 输入区域 -->
			<div class="chat-input">
				<el-input
					v-model="inputMessage"
					type="textarea"
					:rows="3"
					placeholder="请输入您想咨询的问题..."
					@keydown.enter.prevent="handleEnter"
					:disabled="loading"
				/>
				<div class="input-actions">
					<el-button type="primary" @click="sendMessage" :loading="loading" :icon="Promotion">
						发送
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
</template>

<script setup lang="ts" name="chat">
import { ref, reactive, onMounted, nextTick } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Delete, Promotion } from '@element-plus/icons-vue';
import { useUserInfo } from '/@/stores/userInfo';
import { storeToRefs } from 'pinia';
import request from '/@/utils/request';

const stores = useUserInfo();
const { userInfos } = storeToRefs(stores);

// AI和用户头像
const aiAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png';
const userAvatar = 'https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif';

// 消息列表
const messages = ref<Array<{ role: string; content: string; time: Date }>>([]);

// 输入消息
const inputMessage = ref('');

// 加载状态
const loading = ref(false);

// 消息容器引用
const messagesContainer = ref<HTMLElement>();

// 快捷回复
const quickReplies = ref([
	'最近学习压力大，感到很焦虑',
	'不知道如何规划未来的职业方向',
	'和室友相处有些矛盾',
	'感到孤独，不知道如何交朋友',
	'对未来感到迷茫和担忧',
	'情绪低落，提不起精神'
]);

// 初始化欢迎消息
const initWelcomeMessage = () => {
	messages.value.push({
		role: 'ai',
		content: '你好！我是AI心理咨询师，很高兴能为你服务。作为一名大学生，你可能会面临学习、生活、情感等各种问题。请随时告诉我你的困扰，我会尽力帮助你。记住，倾诉本身就是一种疗愈。',
		time: new Date()
	});
	scrollToBottom();
};

// 发送消息
const sendMessage = async () => {
	if (!inputMessage.value.trim()) {
		ElMessage.warning('请输入消息内容');
		return;
	}

	const userMessage = inputMessage.value;

	// 检测危机关键词
	if (checkCrisisKeywords(userMessage)) {
		// 显示危机预警弹窗
		ElMessageBox.alert(
			'我们注意到您提到的情况，这让我们很担心。请相信，您并不孤单，我们愿意帮助您。建议您预约专业咨询师进行深入交流。',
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
			appointmentForm.reason = 'AI对话中检测到需要专业帮助';
		}).catch(() => {
			// 用户点击稍后再说，继续对话
		});
	}

	// 添加用户消息
	messages.value.push({
		role: 'user',
		content: userMessage,
		time: new Date()
	});

	inputMessage.value = '';
	scrollToBottom();

	// 显示加载状态
	loading.value = true;

	try {
		// 调用后端AI接口
		const response = await request({
			url: '/api/chat',
			method: 'post',
			data: {
				message: userMessage,
				username: userInfos.value.userName
			}
		});

		if (response.code === '0' && response.data) {
			// 添加AI回复
			messages.value.push({
				role: 'ai',
				content: response.data.reply,
				time: new Date()
			});
		} else {
			ElMessage.error('获取回复失败，请重试');
		}
	} catch (error) {
		console.error('AI对话错误:', error);
		ElMessage.error('服务暂时不可用，请稍后再试');
	} finally {
		loading.value = false;
		scrollToBottom();
	}
};

// 发送快捷回复
const sendQuickReply = (reply: string) => {
	inputMessage.value = reply;
	sendMessage();
};

// 清空对话
const clearChat = () => {
	messages.value = [];
	initWelcomeMessage();
	ElMessage.success('对话已清空');
};

// 处理回车键
const handleEnter = (e: KeyboardEvent) => {
	if (!e.shiftKey) {
		sendMessage();
	}
};

// 滚动到底部
const scrollToBottom = () => {
	nextTick(() => {
		if (messagesContainer.value) {
			messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
		}
	});
};

// 格式化时间
const formatTime = (time: Date) => {
	const date = new Date(time);
	const hours = String(date.getHours()).padStart(2, '0');
	const minutes = String(date.getMinutes()).padStart(2, '0');
	return `${hours}:${minutes}`;
};

// 危机关键词列表
const crisisKeywords = ['自杀', '自残', '死亡', '不想活', '结束生命', '离开这个世界', '想死', '结束自己', '轻生', '没有希望', '绝望', '活着没有意义'];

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

// 检测危机关键词
const checkCrisisKeywords = (text: string) => {
	return crisisKeywords.some(keyword => text.includes(keyword));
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
					// 重置表单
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

// 页面加载时初始化
onMounted(() => {
	initWelcomeMessage();
});
</script>

<style scoped lang="scss">
.chat-container {
	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;

		.header-left {
			display: flex;
			align-items: center;
			gap: 15px;

			.ai-info {
				.ai-name {
					font-size: 16px;
					font-weight: bold;
					margin-bottom: 4px;
				}

				.ai-status {
					font-size: 12px;
					color: #67c23a;

					&::before {
						content: '';
						display: inline-block;
						width: 8px;
						height: 8px;
						background-color: #67c23a;
						border-radius: 50%;
						margin-right: 6px;
					}
				}
			}
		}
	}

	.chat-messages {
		height: 500px;
		overflow-y: auto;
		padding: 20px;
		background-color: #f5f7fa;
		border-radius: 8px;
		margin-bottom: 20px;

		.message-item {
			display: flex;
			margin-bottom: 20px;

			.message-avatar {
				flex-shrink: 0;
			}

			.message-content {
				max-width: 70%;
				margin-left: 12px;

				.message-text {
					padding: 12px 16px;
					border-radius: 12px;
					line-height: 1.6;
					word-wrap: break-word;
					white-space: pre-wrap;
				}

				.message-time {
					font-size: 12px;
					color: #909399;
					margin-top: 6px;
				}
			}

			&.user-message {
				flex-direction: row-reverse;

				.message-content {
					margin-left: 0;
					margin-right: 12px;
					text-align: right;

					.message-text {
						background-color: #409eff;
						color: white;
					}
				}
			}

			&.ai-message {
				.message-content {
					.message-text {
						background-color: white;
						color: #303133;
						box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
					}
				}
			}
		}

		.typing {
			display: flex;
			align-items: center;
			gap: 4px;
			padding: 12px 16px;

			span {
				width: 8px;
				height: 8px;
				background-color: #909399;
				border-radius: 50%;
				animation: typing 1.4s infinite ease-in-out both;

				&:nth-child(1) {
					animation-delay: -0.32s;
				}

				&:nth-child(2) {
					animation-delay: -0.16s;
				}
			}
		}
	}

	@keyframes typing {
		0%, 80%, 100% {
			transform: scale(0);
		}
		40% {
			transform: scale(1);
		}
	}

	.quick-replies {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
		margin-bottom: 15px;

		.quick-reply-tag {
			cursor: pointer;
			transition: all 0.3s;

			&:hover {
				background-color: #409eff;
				color: white;
				transform: translateY(-2px);
			}
		}
	}

	.chat-input {
		.input-actions {
			display: flex;
			justify-content: flex-end;
			margin-top: 10px;
		}
	}
}
</style>
