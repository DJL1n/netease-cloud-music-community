<template>
	<view class="feedback-root">
		<view class="section-card feedback-item-margin-top">
			<view class="section-title">您在哪方面遇到了问题</view>
			<radio-group class="feedback-type-group" @change="handleTypeChange">
				<label class="type-radio-item" v-for="item in typeOptions" :key="item.value">
					<radio :value="item.value" :checked="type === item.value" color="#0fb700" />
					<text>{{item.label}}</text>
				</label>
			</radio-group>
		</view>

		<view class="section-card feedback-item-margin-top">
			<view class="section-title">意见反馈</view>
			<textarea 
				class="feedback-textarea" 
				v-model="content" 
				placeholder="请详细描述您的问题或建议，我们将不断为您改进..." 
				placeholder-class="placeholder-style"
				maxlength="500"
			/>
			<view class="word-count">{{content.length}}/500</view>
		</view>
		
		<view class="section-card feedback-item-margin-top contact-row">
			<view class="section-title contact-label">联系方式</view>
			<input 
				class="contact-input"
				v-model="contactInfo" 
				placeholder="邮箱或手机号(选填)" 
				placeholder-class="placeholder-style"
			/>
		</view>
		
		<view class="submit-bar">
			<button class="btn-submit" @click="openPopup">提交反馈</button>
		</view>
		
		<uni-popup ref="popup" type="center">
			<view class="popup-content">
				<view class="popup-header">确认提交</view>
				<view class="popup-body">确认发送您的反馈意见吗？</view>
				<view class="popup-footer">
					<view class="popup-btn btn-cancel" @click="cancelPopup">取消</view>
					<view class="popup-btn btn-confirm" @click="confirmPopup">确认</view>
				</view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';
	import uniPopup from '@/components/uni-popup/uni-popup.vue';
	
	export default {
		// 修正：之前是 comments，应为 components
		components: {
			uniPopup
		},
		
		data() {
			return {
				type: "QUESTION",
				content: "",
				contactInfo: "",
				submitting: false,
				typeOptions: [
					{ label: '问题', value: 'QUESTION' },
					{ label: '建议', value: 'SUGGESTION' }, // 修正拼写
					{ label: '其它', value: 'OTHER' }
				]
			}
		},
		methods: {
			handleTypeChange(e) {
				this.type = e.detail.value;
			},
			
			openPopup() {
				if (!this.content.trim()) {
					return uni.showToast({ title: "请输入反馈内容", icon: 'none' });
				}
				this.$refs.popup.open();
			},
			
			cancelPopup() {
				this.$refs.popup.close();
			},
			
			async confirmPopup() {
				this.$refs.popup.close();
				await this.addFeedback();
			},
			
			async addFeedback() {
				if (this.submitting) return;
				this.submitting = true;
				
				uni.showLoading({ title: '提交中...', mask: true });
				
				try {
					await httpUtils.postJson("/setting/addFeedback", {
						type: this.type,
						content: this.content,
						contactInfo: this.contactInfo
					});
					
					uni.showToast({
						title: "提交成功，感谢反馈",
						icon: "success",
						mask: true
					});
					
					// 成功后延迟返回
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
					
				} catch (e) {
					uni.showToast({ title: "提交失败", icon: "none" });
				} finally {
					this.submitting = false;
					uni.hideLoading();
				}
			}
		}
	}
</script>

<style>
	page {
		background-color: #f7f8fa;
		height: 100%;
	}

	.feedback-root {
		padding: 20rpx 30rpx;
		color: #333;
	}

	/* 卡片式容器 */
	.section-card {
		background-color: #ffffff;
		border-radius: 20rpx;
		padding: 30rpx;
		margin-bottom: 24rpx;
	}

	.section-title {
		font-size: 28rpx;
		font-weight: bold;
		color: #1a1a1a;
		margin-bottom: 24rpx;
	}

	/* 单选框组布局 */
	.feedback-type-group {
		display: flex;
		justify-content: flex-start;
	}

	.type-radio-item {
		margin-right: 60rpx;
		display: flex;
		align-items: center;
		font-size: 28rpx;
	}

	.type-radio-item radio {
		transform: scale(0.8);
		margin-right: 8rpx;
	}

	/* 文本域 */
	.feedback-textarea {
		width: 100%;
		height: 240rpx;
		font-size: 28rpx;
		line-height: 1.6;
		background-color: #fafafa;
		padding: 20rpx;
		box-sizing: border-box;
		border-radius: 12rpx;
	}

	.word-count {
		text-align: right;
		font-size: 22rpx;
		color: #bbb;
		margin-top: 10rpx;
	}

	/* 联系方式行 */
	.contact-row {
		display: flex;
		align-items: center;
		padding: 30rpx;
	}

	.contact-label {
		margin-bottom: 0;
		width: 180rpx;
	}

	.contact-input {
		flex: 1;
		font-size: 28rpx;
	}

	.placeholder-style {
		color: #ccc;
		font-size: 28rpx;
	}

	/* 底部提交按钮 */
	.submit-bar {
		margin-top: 80rpx;
		padding: 0 20rpx;
	}

	.btn-submit {
		background: linear-gradient(135deg, #0fb700, #0cc700);
		color: #ffffff;
		border-radius: 50rpx;
		font-size: 32rpx;
		height: 90rpx;
		line-height: 90rpx;
		border: none;
		box-shadow: 0 10rpx 20rpx rgba(15, 183, 0, 0.2);
	}

	.btn-submit:active {
		opacity: 0.8;
		transform: scale(0.98);
	}

	/* 弹窗样式优化 */
	.popup-content {
		background-color: #ffffff;
		width: 560rpx;
		border-radius: 30rpx;
		overflow: hidden;
	}

	.popup-header {
		padding-top: 50rpx;
		text-align: center;
		font-size: 32rpx;
		font-weight: bold;
	}

	.popup-body {
		padding: 40rpx 60rpx 60rpx;
		text-align: center;
		font-size: 28rpx;
		color: #666;
	}

	.popup-footer {
		display: flex;
		border-top: 1rpx solid #eee;
	}

	.popup-btn {
		flex: 1;
		height: 100rpx;
		line-height: 100rpx;
		text-align: center;
		font-size: 30rpx;
	}

	.btn-cancel {
		color: #999;
		border-right: 1rpx solid #eee;
	}

	.btn-confirm {
		color: #0fb700;
		font-weight: bold;
	}
	
	.popup-btn:active {
		background-color: #f9f9f9;
	}
</style>