<template>
	<view class="topic-page">
		<view class="search-sticky">
			<view class="search-bar">
				<icon type="search" size="16" color="#999" />
				<input 
					confirm-type="search" 
					v-model="name" 
					@confirm="handleSearch" 
					placeholder="搜索感兴趣的话题" 
					placeholder-class="ph-style"
					class="search-input"
				/>
				<text v-if="name" class="clear-icon" @tap="clearSearch">×</text>
			</view>
		</view>

		<view class="content-body">
			<view class="topic-list" v-if="topicList.length > 0">
				<view 
					class="topic-card" 
					v-for="(topic, index) in topicList" 
					:key="index" 
					hover-class="item-active"
					@tap="goToTopicMomentList(topic)"
				>
					<image class="topic-cover" :src="topic.coverUrl" mode="aspectFill"></image>
					<view class="topic-main">
						<view class="topic-header">
							<text class="topic-name"># {{topic.name}}</text>
						</view>
						<view class="topic-meta">
							<text class="creator">创建者 @{{topic.createUserName}}</text>
						</view>
						<view class="topic-stats">
							<text class="count-tag">{{topic.momentCount}} 讨论</text>
							<text class="update-info">{{topic.lastUpdateUserName}} 刚刚更新</text>
						</view>
					</view>
					<view class="arrow-icon"></view>
				</view>
			</view>

			<view class="empty-state" v-if="topicList.length === 0 && !isLoading">
				<image src="../../static/icon/empty_data.png" mode="aspectFit" class="empty-img"></image>
				<text>没有找到相关话题</text>
			</view>

			<view class="load-more">
				<text v-if="isLoading">正在努力加载...</text>
				<text v-else-if="isFinished && topicList.length > 0" class="finished">—— 到底啦 ——</text>
			</view>
		</view>
	</view>
</template>

<script>
	import httpUtils from '../../common/util/httpUtils.js';

	export default {
		data() {
			return {
				name: "",
				topicList: [],
				pageNo: 1,
				pageSize: 15,
				isLoading: false,
				isFinished: false
			}
		},

		async onLoad() {
			this.loadData();
		},

		// 下拉刷新
		async onPullDownRefresh() {
			await this.handleSearch();
			uni.stopPullDownRefresh();
		},

		// 触底加载
		onReachBottom() {
			if (!this.isFinished && !this.isLoading) {
				this.loadData();
			}
		},

		methods: {
			async loadData() {
				if (this.isLoading) return;
				this.isLoading = true;

				try {
					let [data] = await httpUtils.postJson("/topic/queryTopic", {
						name: this.name,
						pageNo: this.pageNo,
						pageSize: this.pageSize
					});

					const newList = data.body || [];
					
					// 判断是否加载完成
					if (newList.length < this.pageSize) {
						this.isFinished = true;
					}

					this.topicList = this.topicList.concat(newList);
					this.pageNo++;
				} catch (e) {
					uni.showToast({ title: '加载失败', icon: 'none' });
				} finally {
					this.isLoading = false;
				}
			},

			handleSearch() {
				this.pageNo = 1;
				this.topicList = [];
				this.isFinished = false;
				this.loadData();
			},

			clearSearch() {
				this.name = "";
				this.handleSearch();
			},

			goToTopicMomentList(topic) {
				uni.navigateTo({
					url: `/pages/momentList/momentList?topicName=${encodeURIComponent(topic.name)}&pageType=TOPIC_MOMENT_LIST`
				});
			}
		}
	}
</script>

<style scoped>
	.topic-page {
		min-height: 100vh;
		background-color: #f8f8f8;
	}

	/* 搜索栏吸顶 */
	.search-sticky {
		position: sticky;
		top: 0;
		z-index: 100;
		background-color: #ffffff;
		padding: 20rpx 30rpx;
		border-bottom: 1rpx solid #eee;
	}

	.search-bar {
		display: flex;
		align-items: center;
		background-color: #f1f2f6;
		height: 72rpx;
		padding: 0 24rpx;
		border-radius: 36rpx;
	}

	.search-input {
		flex: 1;
		margin-left: 16rpx;
		font-size: 28rpx;
		color: #333;
	}

	.ph-style { color: #999; }

	.clear-icon {
		padding: 10rpx;
		color: #ccc;
		font-size: 36rpx;
	}

	/* 列表区域 */
	.content-body {
		padding: 20rpx 30rpx;
	}

	.topic-card {
		display: flex;
		align-items: center;
		background-color: #ffffff;
		padding: 24rpx;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 10rpx rgba(0,0,0,0.02);
		position: relative;
	}

	.item-active {
		background-color: #fafafa;
		transform: scale(0.99);
	}

	.topic-cover {
		width: 120rpx;
		height: 120rpx;
		border-radius: 12rpx;
		background-color: #f0f0f0;
		flex-shrink: 0;
	}

	.topic-main {
		flex: 1;
		margin-left: 24rpx;
		overflow: hidden;
	}

	.topic-name {
		font-size: 32rpx;
		font-weight: bold;
		color: #1a1a1a;
	}

	.topic-meta {
		margin: 8rpx 0;
	}

	.creator {
		font-size: 24rpx;
		color: #666;
	}

	.topic-stats {
		display: flex;
		align-items: center;
		font-size: 22rpx;
	}

	.count-tag {
		background-color: #fff1f0;
		color: #f6423d;
		padding: 2rpx 12rpx;
		border-radius: 4rpx;
		margin-right: 16rpx;
	}

	.update-info {
		color: #999;
	}

	/* 右侧箭头指示器 */
	.arrow-icon {
		width: 12rpx;
		height: 12rpx;
		border-top: 3rpx solid #ddd;
		border-right: 3rpx solid #ddd;
		transform: rotate(45deg);
		margin-left: 10rpx;
	}

	/* 辅助状态 */
	.load-more {
		text-align: center;
		padding: 40rpx 0;
		color: #999;
		font-size: 24rpx;
	}
	
	.finished { color: #ccc; }

	.empty-state {
		padding-top: 200rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		color: #999;
		font-size: 28rpx;
	}

	.empty-img {
		width: 200rpx;
		height: 200rpx;
		margin-bottom: 20rpx;
		opacity: 0.5;
	}
</style>