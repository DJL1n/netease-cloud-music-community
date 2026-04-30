<template>
	<view class="square-root">
		<view class="tab-nav-main-wrapper">
			<view class="tab-nav-main">
				<view class="tab-nav-list">
					<view 
						v-for="(item, index) in tabs" 
						:key="index"
						class="tab-nav-item" 
						:class="curTabIndex === index ? 'tab-nav-item-active' : ''" 
						@click="updateCurTabIndex(index)"
					>
						{{item}}
						<view v-if="curTabIndex === index" class="tab-nav-dot"></view>
					</view>
				</view>
			</view>
		</view>

		<swiper class="tab-content" :duration="300" :current="curTabIndex" @change="swiperChange">
			<swiper-item class="tab-content-item">
				<scroll-view scroll-y class="scroll-v" @scrolltolower="onReachBottom">
					<view class="card-wrapper">
						<moment 
							v-for="(item, index) in momentInfo.momentList" 
							:key="index" 
							:moment="item" 
							momentPageType="LIST" 
							@updateMomentLikeCount="updateMomentLikeCount($event, item)"
							@updateMomentHasLiked="updateMomentHasLiked($event, item)">
						</moment>
						<view class="loading-text" v-if="momentInfo.momentList.length > 0">已经到底啦 ~</view>
					</view>
				</scroll-view>
			</swiper-item>

			<swiper-item class="tab-content-item">
				<scroll-view scroll-y class="scroll-v" @scrolltolower="onReachBottom">
					<view class="video-grid">
						<videoItem 
							v-for="(item, index) in videoInfo.momentList" 
							:key="index" 
							:moment="item" 
							@updateMomentLikeCount="updateMomentLikeCount($event, item)"
							@updateMomentHasLiked="updateMomentHasLiked($event, item)">
						</videoItem>
					</view>
				</scroll-view>
			</swiper-item>

			<swiper-item class="tab-content-item">
				<scroll-view scroll-y class="scroll-v" @scrolltolower="onReachBottom">
					<view class="album-wrapper">
						<imageItem 
							v-for="(imageList, date) in imageInfo.imageMap" 
							:key="date" 
							:date="date" 
							:imageList="imageList">
						</imageItem>
					</view>
				</scroll-view>
			</swiper-item>
		</swiper>

		<view class="fab-btn" @click="openPopup">
			<view class="fab-icon">+</view>
		</view>

		<uni-popup ref="popup" type="bottom" :safe-area="false">
			<view class="popup-card">
				<view class="popup-handle"></view>
				<view class="popup-header">开启你的音乐创作</view>
				<view class="popup-body">
					<view class="popup-item" @click="toPublishMoment">
						<view class="icon-box moment-bg">
							<image src="../../static/icon/publish-moment.png" mode="aspectFill"></image>
						</view>
						<text>发动态</text>
					</view>
					<view class="popup-item" @click="toPublishVideo">
						<view class="icon-box video-bg">
							<image src="../../static/icon/publish-video.png" mode="aspectFill"></image>
						</view>
						<text>发布视频</text>
					</view>
				</view>
				<view class="popup-close" @click="closePopup">取消</view>
			</view>
		</uni-popup>
	</view>
</template>

<script>
	import uniPopup from '@/components/uni-popup/uni-popup.vue';
	import httpUtils from '../../common/util/httpUtils.js';
	import moment from '../../components/moment/moment.vue';
	import videoItem from '../../components/videoItem/videoItem.vue';
	import imageItem from '../../components/imageItem/imageItem.vue';

	export default {
		components: { moment, videoItem, imageItem, uniPopup },
		data() {
			return {
				tabs: ['动态', '视频', '相册'],
				curTabIndex: 0,
				momentInfo: { pageNo: 1, pageSize: 20, momentList: [] },
				videoInfo: { pageNo: 1, pageSize: 20, momentList: [] },
				imageInfo: { pageNo: 1, pageSize: 20, imageMap: {} }
			}
		},
		async onLoad() {
			await this.initData();
			// 监听关注状态
			uni.$on('updateMomentHasFollowed', event => {
				this.handleFollowStatus(this.momentInfo.momentList, event);
				this.handleFollowStatus(this.videoInfo.momentList, event);
			});
		},
		methods: {
			async initData() {
				uni.showLoading({ title: '加载中...' });
				await Promise.all([
					this.loadMomentInfo(),
					this.loadVideoInfo(),
					this.loadImageInfo()
				]);
				uni.hideLoading();
			},
			handleFollowStatus(list, event) {
				let item = list.find(m => m.id === event.id);
				if(item) item.hasFollowed = event.hasFollowed;
			},
			updateCurTabIndex(index) {
				this.curTabIndex = index;
			},
			swiperChange(e) {
				if (e.detail.source === 'touch') {
					this.curTabIndex = e.detail.current;
				}
			},
			openPopup() { this.$refs.popup.open(); },
			closePopup() { this.$refs.popup.close(); },
			
			// API 加载逻辑保持不变
			async loadMomentInfo() {
				let [data] = await httpUtils.postJson("/square/querySquareMoment", {
					pageNo: this.momentInfo.pageNo, pageSize: this.momentInfo.pageSize
				});
				if(data && data.body) {
					this.momentInfo.momentList = this.momentInfo.momentList.concat(data.body);
					this.momentInfo.pageNo++;
				}
			},
			async loadVideoInfo() {
				let [data] = await httpUtils.postJson("/square/querySquareMoment", {
					pageNo: this.videoInfo.pageNo, pageSize: this.videoInfo.pageSize,
					momentType: 'VIDEO', repostMomentId: 0
				});
				if(data && data.body) {
					this.videoInfo.momentList = this.videoInfo.momentList.concat(data.body);
					this.videoInfo.pageNo++;
				}
			},
			async loadImageInfo() {
				let [data] = await httpUtils.postJson("/square/querySquareImage", {
					pageNo: this.imageInfo.pageNo, pageSize: this.imageInfo.pageSize
				});
				if(data && data.body) {
					let dateToImageList = data.body;
					for (let date in dateToImageList) {
						if (!this.imageInfo.imageMap[date]) {
							this.$set(this.imageInfo.imageMap, date, []);
						}
						this.imageInfo.imageMap[date] = this.imageInfo.imageMap[date].concat(dateToImageList[date]);
					}
					this.imageInfo.pageNo++;
				}
			},
			onReachBottom() {
				if (this.curTabIndex === 0) this.loadMomentInfo();
				else if (this.curTabIndex === 1) this.loadVideoInfo();
				else this.loadImageInfo();
			},
			toPublishMoment() { 
				this.closePopup();
				uni.navigateTo({ url: `../publishMoment/publishMoment?publishType=MOMENT` }); 
			},
			toPublishVideo() {
				this.closePopup();
				uni.chooseVideo({
					count: 1,
					success: (res) => {
						uni.navigateTo({ url: `../publishMoment/publishMoment?publishType=VIDEO&tempVideoPath=${res.tempFilePath}&videoOriginalTitle=${res.name}&videoWidth=${res.width}&videoHeight=${res.height}` });
					}
				});
			},
			updateMomentLikeCount(count, item) { item.likeCount = count; },
			updateMomentHasLiked(status, item) { item.hasLiked = status; }
		}
	}
</script>

<style>
	/* 页面基础背景 */
	.square-root {
		background-color: #f8f9fb;
		height: 100vh;
		display: flex;
		flex-direction: column;
	}

	.tab-nav-main-wrapper {
		background-color: #ffffff;
		padding-top: env(safe-area-inset-top);
	}

	.tab-nav-main {
		display: flex;
		justify-content: center;
		height: 100rpx;
		align-items: center;
	}

	.tab-nav-list {
		display: flex;
		flex-direction: row;
		gap: 60rpx;
	}

	.tab-nav-item {
		font-size: 30rpx;
		color: #999;
		position: relative;
		transition: all 0.2s;
	}

	.tab-nav-item-active {
		color: #1a1a1a;
		font-weight: bold;
		font-size: 34rpx;
	}

	.tab-nav-dot {
		position: absolute;
		bottom: -12rpx;
		left: 50%;
		transform: translateX(-50%);
		width: 24rpx;
		height: 6rpx;
		background: #ff4500;
		border-radius: 10rpx;
	}

	.tab-content { flex: 1; }
	.scroll-v { height: 100%; }
	.card-wrapper, .video-grid, .album-wrapper { padding: 20rpx 30rpx; }

	.loading-text {
		text-align: center;
		font-size: 24rpx;
		color: #ccc;
		padding: 40rpx 0;
	}

	.fab-btn {
		position: fixed;
		right: 40rpx;
		bottom: 60rpx;
		width: 100rpx;
		height: 100rpx;
		background: linear-gradient(135deg, #ff4500 0%, #ff8c00 100%);
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 10rpx 20rpx rgba(255, 69, 0, 0.3);
		z-index: 99;
	}

	.fab-icon { color: white; font-size: 50rpx; }

	.popup-card {
		background: #ffffff;
		border-top-left-radius: 40rpx;
		border-top-right-radius: 40rpx;
		padding: 30rpx 40rpx calc(40rpx + env(safe-area-inset-bottom));
	}

	.popup-handle {
		width: 60rpx;
		height: 8rpx;
		background: #eee;
		border-radius: 10rpx;
		margin: 0 auto 30rpx;
	}

	.popup-header {
		font-size: 32rpx;
		font-weight: bold;
		text-align: center;
		margin-bottom: 40rpx;
	}

	.popup-body {
		display: flex;
		justify-content: space-around;
		margin-bottom: 30rpx;
	}

	.popup-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 15rpx;
	}

	.icon-box {
		width: 120rpx;
		height: 120rpx;
		border-radius: 35rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.moment-bg { background: #fff5f5; }
	.video-bg { background: #f0f7ff; }
	.icon-box image { width: 50rpx; height: 50rpx; }
	.popup-item text { font-size: 26rpx; color: #666; }
	.popup-close {
		height: 90rpx;
		line-height: 90rpx;
		text-align: center;
		font-size: 28rpx;
		color: #999;
		border-top: 1rpx solid #f5f5f5;
	}
</style>