<template>
	<view class="publish-page">
		<block v-if="publishType === 'VIDEO'">
			<view class="video-preview-card">
				<view class="cover-box">
					<image v-if="video.coverUrl" :src="video.coverUrl" mode="aspectFill" class="full-img"></image>
					<view v-else class="cover-placeholder">等待封面...</view>
				</view>
				<view class="video-status-info">
					<view class="video-title-row">
						<text class="label">文件:</text>
						<text class="filename">{{ video.title || videoOriginalTitle }}</text>
					</view>
					<view class="progress-container" v-if="!videoUploadComplete">
						<view class="progress-bar">
							<view class="progress-inner" :style="{ width: videoUploadPercent + '%' }"></view>
						</view>
						<text class="progress-text">{{ videoUploadPercent }}%</text>
					</view>
					<view class="success-tag" v-else>
						<icon type="success" size="14" color="#52c41a" />
						<text>视频处理完成</text>
					</view>
				</view>
			</view>

			<scroll-view scroll-x class="cover-selector-scroll">
				<view class="selector-wrapper">
					<view class="upload-custom-cover" @tap="chooseVideoCover">
						<text class="icon-add">+</text>
						<text>自定义封面</text>
					</view>
					<image 
						v-for="(v, idx) in videoCoverList" 
						:key="idx" 
						:src="v.url" 
						class="generated-cover-item"
						:class="{ 'active': video.coverUrl === v.url }"
						@tap="selectVideoCover(v)"
					/>
				</view>
			</scroll-view>

			<view class="input-group">
				<input class="title-input" v-model="video.title" placeholder="给视频取个有吸引力的标题..." />
			</view>
		</block>

		<view class="text-input-area">
			<textarea 
				v-model="textContent" 
				class="main-textarea" 
				:placeholder="publishType === 'REPOST' ? '转发语...' : '分享这一刻的心情...'"
				maxlength="500"
			/>
		</view>

		<view class="image-grid" v-if="publishType === 'MOMENT'">
			<view class="grid-item" v-for="(img, index) in imageTempList" :key="index">
				<image :src="img.path" mode="aspectFill" class="full-img" @tap="previewImage(index)"></image>
				<view class="del-btn" @tap.stop="removeImage(index)">×</view>
			</view>
			<view class="grid-item add-btn" v-if="imageTempList.length < 9" @tap="chooseImage">
				<view class="plus">+</view>
			</view>
		</view>

		<view class="bottom-toolbar">
			<view class="tool-icons">
				<image src="/static/icon/publish_at.png" class="icon"></image>
				<image src="/static/icon/publish_topic.png" class="icon"></image>
				<image src="/static/icon/publish_tag.png" class="icon"></image>
			</view>

			<view class="submit-section">
				<text class="char-count" :class="{'warn': textContent.length > 450}">{{ textContent.length }}/500</text>
				<button 
					class="pub-btn" 
					:loading="isPublishing" 
					:disabled="isPublishing || (publishType === 'VIDEO' && !videoUploadComplete)"
					@tap="handlePublish"
				>
					发布
				</button>
			</view>
		</view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';

	export default {
		data() {
			return {
				publishType: "MOMENT", // MOMENT, VIDEO, REPOST
				isPublishing: false,
				
				// 视频相关
				videoOriginalTitle: "",
				videoUploadComplete: false,
				videoUploadPercent: 0,
				video: { title: "", url: "", width: 0, height: 0, coverUrl: "", coverWidth: 0, coverHeight: 0 },
				videoCoverList: [],

				// 图片与文本
				imageTempList: [],
				textContent: "",
				repostMomentId: null
			}
		},
		computed: {
			momentType() {
				if (this.publishType === 'VIDEO') return "VIDEO";
				return this.imageTempList.length > 0 ? "IMAGE" : "TEXT";
			}
		},
		onLoad(options) {
			this.publishType = options.publishType || 'MOMENT';
			if (this.publishType === 'VIDEO') this.initVideoUpload(options);
			if (this.publishType === 'REPOST') this.repostMomentId = options.repostMomentId;
		},
		methods: {
			// 初始化视频上传
			initVideoUpload(options) {
				this.videoOriginalTitle = options.videoOriginalTitle;
				this.video.width = options.videoWidth;
				this.video.height = options.videoHeight;

				const uploadTask = uni.uploadFile({
					url: getApp().globalData.domain + "/oss/uploadImageOrVideo",
					filePath: options.tempVideoPath,
					name: 'file',
					header: { "token": uni.getStorageSync("loginUser").token },
					success: async (res) => {
						const result = JSON.parse(res.data);
						this.video.url = result.body;
						this.videoUploadComplete = true;
						// 获取系统推荐封面
						const [coverRes] = await httpUtils.postJson("/video/queryVideoCover", { videoPath: result.body });
						this.videoCoverList = coverRes.body || [];
						if (this.videoCoverList.length > 0) this.selectVideoCover(this.videoCoverList[0]);
					},
					fail: () => {
						uni.showToast({ title: '视频上传失败', icon: 'none' });
					}
				});

				uploadTask.onProgressUpdate((res) => {
					this.videoUploadPercent = res.progress;
				});
			},

			async chooseImage() {
				const [err, res] = await uni.chooseImage({
					count: 9 - this.imageTempList.length,
					sizeType: ['compressed'], 
					sourceType: ['album', 'camera']
				});
				
				if (!res) return;

				for (let path of res.tempFilePaths) {
					const [infoErr, info] = await uni.getImageInfo({ src: path });
					this.imageTempList.push({ path, width: info.width, height: info.height });
				}
			},

			removeImage(index) {
				this.imageTempList.splice(index, 1);
			},

			selectVideoCover(coverObj) {
				this.video.coverUrl = coverObj.url;
				this.video.coverWidth = coverObj.width;
				this.video.coverHeight = coverObj.height;
			},

			async handlePublish() {
				// 表单校验
				if (!this.textContent.trim() && this.momentType === 'TEXT') {
					return uni.showToast({ title: '写点什么吧...', icon: 'none' });
				}

				this.isPublishing = true;
				uni.showLoading({ title: '发布中...', mask: true });

				try {
					let payload = {
						textContent: this.textContent,
						momentType: this.momentType
					};

					// 分支逻辑
					if (this.publishType === 'REPOST') {
						payload.repostMomentId = this.repostMomentId;
						await httpUtils.postJson("/repost/repost", payload);
					} else {
						// 如果有图片，并行上传
						if (this.imageTempList.length > 0) {
							const uploadPromises = this.imageTempList.map(img => httpUtils.uploadFile(img.path));
							const urls = await Promise.all(uploadPromises);
							payload.imageList = urls.map((url, index) => ({
								url: url[0], // 假设 uploadFile 返回结构为 [url]
								width: this.imageTempList[index].width,
								height: this.imageTempList[index].height
							}));
						}
						if (this.momentType === 'VIDEO') payload.video = this.video;
						
						await httpUtils.postJson("/moment/publishMoment", payload);
					}

					uni.showToast({ title: '发布成功' });
					setTimeout(() => uni.reLaunch({ url: "/pages/square/square" }), 1000);

				} catch (e) {
					console.error(e);
				} finally {
					this.isPublishing = false;
					uni.hideLoading();
				}
			}
		}
	}
</script>

<style scoped>
	.publish-page {
		padding-bottom: 120rpx;
		background-color: #fff;
		min-height: 100vh;
	}

	/* 视频预览卡片 */
	.video-preview-card {
		display: flex;
		margin: 30rpx;
		background: #f8f9fa;
		border-radius: 16rpx;
		padding: 20rpx;
	}
	.cover-box {
		width: 200rpx;
		height: 200rpx;
		background: #eee;
		border-radius: 8rpx;
		overflow: hidden;
	}
	.video-status-info {
		flex: 1;
		padding-left: 24rpx;
		display: flex;
		flex-direction: column;
		justify-content: center;
	}
	.progress-bar {
		height: 8rpx;
		background: #e9ecef;
		border-radius: 4rpx;
		margin: 16rpx 0;
		overflow: hidden;
	}
	.progress-inner {
		height: 100%;
		background: #f6423d;
		transition: width 0.3s;
	}

	/* 图片网格 */
	.image-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 15rpx;
		padding: 30rpx;
	}
	.grid-item {
		aspect-ratio: 1;
		position: relative;
		background: #f1f1f1;
		border-radius: 8rpx;
	}
	.del-btn {
		position: absolute;
		top: -10rpx;
		right: -10rpx;
		background: rgba(0,0,0,0.6);
		color: #fff;
		width: 40rpx;
		height: 40rpx;
		line-height: 36rpx;
		text-align: center;
		border-radius: 50%;
	}

	/* 底部工具栏 */
	.bottom-toolbar {
		position: fixed;
		bottom: 0;
		width: 100%;
		background: #fff;
		border-top: 1rpx solid #eee;
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 30rpx;
		box-sizing: border-box;
	}
	.tool-icons { display: flex; }
	.tool-icons .icon { width: 44rpx; height: 44rpx; margin-right: 30rpx; }
	
	.submit-section { display: flex; align-items: center; }
	.char-count { font-size: 24rpx; color: #999; margin-right: 20rpx; }
	.pub-btn {
		background: #f6423d;
		color: #fff;
		font-size: 28rpx;
		padding: 0 40rpx;
		height: 64rpx;
		line-height: 64rpx;
		border-radius: 32rpx;
	}
	.full-img { width: 100%; height: 100%; }
</style>