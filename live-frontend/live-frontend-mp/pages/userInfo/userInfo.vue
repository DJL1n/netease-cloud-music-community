<template>
	<view class="user-info-page">
		<view class="info-group">
			<view class="info-item avatar-item" @tap="updateAvatarUrl" hover-class="item-active">
				<text class="info-label">头像</text>
				<view class="info-value">
					<image class="avatar-img" :src="userInfo.avatarUrl || '/static/default-avatar.png'" mode="aspectFill"></image>
				</view>
				<view class="arrow-right"></view>
			</view>

			<view class="info-item" v-for="(item, key) in fieldConfigs" :key="key" @tap="openEditPopup(key)" hover-class="item-active">
				<text class="info-label">{{item.label}}</text>
				<view class="info-value">
					<text class="value-text">{{ formatValue(key) }}</text>
				</view>
				<view class="arrow-right"></view>
			</view>

			<navigator class="info-item" url="/pages/cityList/cityList" hover-class="item-active">
				<text class="info-label">地区</text>
				<view class="info-value">
					<text class="value-text">{{userInfo.province || ''}} {{userInfo.city || ''}}</text>
				</view>
				<view class="arrow-right"></view>
			</navigator>
		</view>

		<uni-popup ref="popup" type="center" :mask-click="false">
			<view class="popup-box">
				<view class="popup-header">{{ currentConfig.label }}</view>
				
				<view class="popup-body">
					<radio-group v-if="editingKey === 'GENDER'" class="gender-group" @change="onGenderChange">
						<label class="radio-label">
							<radio value="1" :checked="tempValue == 1" color="#f6423d" /> 男
						</label>
						<label class="radio-label">
							<radio value="2" :checked="tempValue == 2" color="#f6423d" /> 女
						</label>
					</radio-group>

					<textarea v-else-if="editingKey === 'DESCRIPTION'" 
						v-model="tempValue" 
						class="edit-textarea" 
						:maxlength="255" 
						placeholder="展示个性的机会到了..."
						auto-focus
					/>

					<input v-else 
						v-model="tempValue" 
						class="edit-input" 
						:maxlength="50" 
						:placeholder="'请输入' + currentConfig.label"
						auto-focus
					/>
					
					<view class="char-count" v-if="editingKey !== 'GENDER'">
						{{ tempValue ? tempValue.length : 0 }}/{{ editingKey === 'DESCRIPTION' ? 255 : 50 }}
					</view>
				</view>

				<view class="popup-footer">
					<view class="btn-cancel" @tap="closePopup">取消</view>
					<view class="btn-confirm" @tap="submitUpdate">确定</view>
				</view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';

	export default {
		data() {
			return {
				userInfo: {},
				editingKey: '', // 当前正在编辑的字段 key
				tempValue: '',  // 弹窗中的临时值
				// 字段配置映射
				fieldConfigs: {
					'NAME': { label: '昵称', field: 'name' },
					'GENDER': { label: '性别', field: 'gender' },
					'UNIVERSITY': { label: '大学', field: 'university' },
					'DESCRIPTION': { label: '个人签名', field: 'description' }
				}
			}
		},
		computed: {
			currentConfig() {
				return this.fieldConfigs[this.editingKey] || {};
			}
		},
		async onShow() {
			this.loadUserInfo();
		},
		methods: {
			async loadUserInfo() {
				uni.showLoading({ title: '加载中' });
				const [res] = await httpUtils.postJson("/user/getUserInfo", {});
				this.userInfo = res.body;
				uni.hideLoading();
			},

			formatValue(key) {
				const val = this.userInfo[this.fieldConfigs[key].field];
				if (key === 'GENDER') return val === 1 ? '男' : '女';
				return val || '未填写';
			},

			openEditPopup(key) {
				this.editingKey = key;
				this.tempValue = this.userInfo[this.fieldConfigs[key].field];
				this.$refs.popup.open();
			},

			closePopup() {
				this.$refs.popup.close();
				this.editingKey = '';
			},

			onGenderChange(e) {
				this.tempValue = parseInt(e.detail.value);
			},

			async submitUpdate() {
				// 基础校验
				if (typeof this.tempValue === 'string' && !this.tempValue.trim() && this.editingKey === 'NAME') {
					return uni.showToast({ title: '昵称不能为空', icon: 'none' });
				}

				uni.showLoading({ title: '保存中...', mask: true });
				
				const payload = {};
				payload[this.currentConfig.field] = this.tempValue;

				try {
					await httpUtils.postJson("/user/updateUserInfo", payload);
					this.userInfo[this.currentConfig.field] = this.tempValue; // 前端同步更新
					this.closePopup();
					uni.showToast({ title: '修改成功' });
				} catch (e) {
					console.error(e);
				} finally {
					uni.hideLoading();
				}
			},

			updateAvatarUrl() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					success: async (res) => {
						uni.showLoading({ title: '上传中...' });
						const [url] = await httpUtils.uploadFile(res.tempFilePaths[0]);
						await httpUtils.postJson("/user/updateUserInfo", { avatarUrl: url });
						this.userInfo.avatarUrl = url;
						uni.hideLoading();
						uni.showToast({ title: '头像已更新' });
					}
				});
			}
		}
	}
</script>

<style scoped>
	.user-info-page {
		min-height: 100vh;
		background-color: #f7f7f7;
		padding-top: 20rpx;
	}

	.info-group {
		background-color: #fff;
	}

	.info-item {
		display: flex;
		align-items: center;
		padding: 30rpx 40rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}
	
	.info-item:last-child { border-bottom: none; }

	.item-active { background-color: #f9f9f9; }

	.info-label {
		font-size: 30rpx;
		color: #333;
		width: 160rpx;
	}

	.info-value {
		flex: 1;
		display: flex;
		justify-content: flex-end;
		margin-right: 20rpx;
		overflow: hidden;
	}

	.value-text {
		font-size: 28rpx;
		color: #999;
		text-align: right;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.avatar-img {
		width: 100rpx;
		height: 100rpx;
		border-radius: 12rpx;
		background-color: #f0f0f0;
	}

	.arrow-right {
		width: 14rpx;
		height: 14rpx;
		border-top: 3rpx solid #ccc;
		border-right: 3rpx solid #ccc;
		transform: rotate(45deg);
	}

	/* 弹窗样式 */
	.popup-box {
		width: 600rpx;
		background: #fff;
		border-radius: 24rpx;
		overflow: hidden;
	}

	.popup-header {
		padding: 40rpx 0 20rpx;
		text-align: center;
		font-size: 32rpx;
		font-weight: bold;
	}

	.popup-body {
		padding: 30rpx 40rpx;
	}

	.edit-input {
		background: #f5f6f7;
		height: 80rpx;
		border-radius: 12rpx;
		padding: 0 24rpx;
		font-size: 28rpx;
	}

	.edit-textarea {
		background: #f5f6f7;
		width: 100%;
		height: 200rpx;
		border-radius: 12rpx;
		padding: 20rpx;
		font-size: 28rpx;
		box-sizing: border-box;
	}

	.gender-group {
		display: flex;
		justify-content: space-around;
		padding: 20rpx 0;
	}

	.char-count {
		text-align: right;
		font-size: 22rpx;
		color: #ccc;
		margin-top: 10rpx;
	}

	.popup-footer {
		display: flex;
		border-top: 1rpx solid #eee;
		margin-top: 20rpx;
	}

	.btn-cancel, .btn-confirm {
		flex: 1;
		height: 100rpx;
		line-height: 100rpx;
		text-align: center;
		font-size: 30rpx;
	}

	.btn-cancel { color: #666; border-right: 1rpx solid #eee; }
	.btn-confirm { color: #f6423d; font-weight: bold; }
</style>