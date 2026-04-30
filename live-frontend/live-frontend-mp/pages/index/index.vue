<template>
	<view class="container">
		<view class="header-bg"></view>

		<view class="search-container">
			<view class="search-bar">
				<image src="../../static/icon/search.png" class="search-icon"></image>
				<input
					placeholder="搜索 AI 推荐的宝藏音乐"
					placeholder-class="search-input-placeholder"
					class="search-input"
					confirm-type="search"
					@confirm="searchMe"
				/>
			</view>
		</view>

		<view class="swiper-wrapper">
			<swiper
				:indicator-dots="true"
				indicator-active-color="#ff4500"
				:autoplay="true"
				interval="3500"
				duration="500"
				class="swiper"
				circular="true"
				v-if="swiperList && swiperList.length > 0"
			>
				<swiper-item v-for="item in swiperList" :key="item.id">
					<view class="swiper-item-box" @click="goPage(item)">
						<image :src="item.coverUrl || fallbackCover" mode="aspectFill" class="swiper-image"></image>
					</view>
				</swiper-item>
			</swiper>
			<view v-else class="swiper-empty">正在调音...</view>
		</view>

		<view class="section ai-section">
			<view class="section-header">
				<view class="ai-title-box">
					<text class="section-title">AI 灵感雷达</text>
					<text class="ai-tag">Beta</text>
				</view>
				<text class="section-more" @click="changeAiBatch">换一批</text>
			</view>

			<view class="ai-card">
				<view class="ai-card-content">
					<image class="ai-avatar" :src="currentAiCard.coverUrl || firstSwiperCover" mode="aspectFill"></image>

					<view class="ai-info">
						<text class="ai-main-text">{{ currentAiCard.mainText }}</text>
						<text class="ai-sub-text">{{ currentAiCard.subText }}</text>
						<view class="ai-meta">
							<text class="ai-song-name">{{ currentAiCard.title }}</text>
							<text class="ai-song-split">·</text>
							<text class="ai-song-artist">{{ currentAiCard.artist }}</text>
						</view>
					</view>

					<view class="ai-play-btn" @click="playAiCard">
						<text>▶</text>
					</view>
				</view>
			</view>
		</view>

		<view class="nav-grid">
			<view class="nav-item" v-for="item in navList" :key="item.name" @click="goPage(item)">
				<view class="nav-icon-box" :style="{ background: item.color }">
					<text class="nav-icon-text">{{ item.icon }}</text>
				</view>
				<text class="nav-label">{{ item.name }}</text>
			</view>
		</view>

		<view class="section">
			<view class="section-header">
				<text class="section-title">最近热门</text>
				<text class="section-more" @click="goMore('hot')">更多 ></text>
			</view>

			<scroll-view scroll-x class="scroll-h">
				<view class="scroll-item" v-for="item in hotList" :key="item.id" @click="goPage(item)">
					<image class="scroll-item-img" :src="item.coverUrl" mode="aspectFill"></image>
					<text class="scroll-item-title">{{ item.title }}</text>
					<text class="scroll-item-desc">{{ item.desc }}</text>
				</view>
			</scroll-view>
		</view>

		<view class="section">
			<view class="section-header">
				<text class="section-title">社区动态</text>
				<text class="section-more" @click="goMore('community')">更多 ></text>
			</view>

			<view class="card-grid">
				<view class="music-card" v-for="item in communityList" :key="item.id" @click="goPage(item)">
					<image class="card-cover" :src="item.coverUrl" mode="aspectFill"></image>

					<view class="card-info">
						<text class="card-title">{{ item.title }}</text>

						<view class="card-bottom">
							<text class="card-user">{{ item.userName }}</text>
							<text class="card-like">❤ {{ item.likes }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<view class="footer-spacing"></view>
	</view>
</template>

<script>
import httpUtils from '../../common/util/httpUtils.js';

export default {
	data() {
		return {
			fallbackCover: '/static/index/default-cover.jpg',

			swiperList: [],
			navList: [],
			hotList: [],
			communityList: [],
			aiPool: [],
			aiRecommendList: [],
			aiCursor: 0,

			userProfile: {
				likedTags: ['治愈', '独立流行', '城市感', '晚风', '律动'],
				preferredScenes: ['下午', '通勤', '夜晚'],
				preferredArtists: ['落日飞车', '告五人', '夏日入侵企画']
			}
		};
	},

	computed: {
		firstSwiperCover() {
			if (this.swiperList.length > 0 && this.swiperList[0] && this.swiperList[0].coverUrl) {
				return this.swiperList[0].coverUrl;
			}
			return this.fallbackCover;
		},

		currentAiCard() {
			if (this.aiRecommendList.length > 0) {
				return this.aiRecommendList[this.aiCursor];
			}

			return {
				title: '慢慢靠近你',
				artist: 'City Breeze',
				coverUrl: this.fallbackCover,
				mainText: '基于你的近期红心，推荐这首单曲',
				subText: '这首歌的律动很适合你现在的下午'
			};
		}
	},

	async onLoad() {
		await this.initData();
	},

	async onPullDownRefresh() {
		await this.initData();
		uni.stopPullDownRefresh();
	},

	methods: {
		async initData() {
			this.initLocalData();
			this.buildAiRecommendation();

			await this.tryCheckLogin();
			await this.tryLoadRemoteSwiper();
			await this.tryLoadRemoteIndexBlock();
			await this.tryLoadRemoteRecommendation();
			await this.tryUseAiCopy();
		},

		initLocalData() {
			this.swiperList = [
				{
					id: 'banner-1',
					coverUrl: '/static/index/banner-1.png',
					url: '/pages/videoList/videoList',
					openType: 'navigate'
				},
				{
					id: 'banner-2',
					coverUrl: '/static/index/banner-2.png',
					url: '/pages/topicList/topicList',
					openType: 'navigate'
				},
				{
					id: 'banner-3',
					coverUrl: '/static/index/banner-3.png',
					url: '/pages/discover/discover',
					openType: 'switchTab'
				}
			];

			this.navList = [
				{
					name: '每日推荐',
					icon: '🎸',
					color: '#FFF1F0',
					url: '/pages/discover/discover',
					openType: 'switchTab'
				},
				{
					name: '歌单广场',
					icon: '📻',
					color: '#E6F7FF',
					url: '/pages/square/square',
					openType: 'switchTab'
				},
				{
					name: '排行榜',
					icon: '📊',
					color: '#F9F0FF',
					url: '/pages/topicList/topicList',
					openType: 'navigate'
				},
				{
					name: '新歌速递',
					icon: '✨',
					color: '#FFFBE6',
					url: '/pages/videoList/videoList',
					openType: 'navigate'
				}
			];

			this.hotList = [
				{
					id: 'hot-1',
					title: '日落通勤站',
					desc: '下班路上一秒入戏',
					coverUrl: '/static/index/hot-1.jpg',
					url: '/pages/videoList/videoList',
					openType: 'navigate'
				},
				{
					id: 'hot-2',
					title: '城市晚风备忘录',
					desc: '适合耳机音量开到 60%',
					coverUrl: '/static/index/hot-2.jpg',
					url: '/pages/videoList/videoList',
					openType: 'navigate'
				},
				{
					id: 'hot-3',
					title: '卧室夜放电',
					desc: '轻电子与柔和鼓点',
					coverUrl: '/static/index/hot-3.jpg',
					url: '/pages/topicList/topicList',
					openType: 'navigate'
				},
				{
					id: 'hot-4',
					title: '周末晴天公路',
					desc: '明亮、松弛、适合出发',
					coverUrl: '/static/index/hot-4.jpg',
					url: '/pages/activityList/activityList',
					openType: 'navigate'
				},
				{
					id: 'hot-5',
					title: '凌晨两点霓虹',
					desc: '微醺感 city pop',
					coverUrl: '/static/index/hot-5.jpg',
					url: '/pages/videoList/videoList',
					openType: 'navigate'
				}
			];

			this.communityList = [
				{
					id: 'community-1',
					title: '把《海岸线来信》做成了夜骑歌单，氛围感太满了',
					userName: '@夏末汽水',
					likes: 128,
					coverUrl: '/static/index/community-1.jpg',
					url: '/pages/momentList/momentList',
					openType: 'navigate'
				},
				{
					id: 'community-2',
					title: '这首前奏一出来就知道今晚要单曲循环了',
					userName: '@晚风收藏夹',
					likes: 96,
					coverUrl: '/static/index/community-2.jpg',
					url: '/pages/momentList/momentList',
					openType: 'navigate'
				},
				{
					id: 'community-3',
					title: '今天挖到一首很像落日海边的歌，谁懂这种感觉',
					userName: '@岛屿听众',
					likes: 203,
					coverUrl: '/static/index/community-3.jpg',
					url: '/pages/square/square',
					openType: 'switchTab'
				},
				{
					id: 'community-4',
					title: '耳机党必听，这种低频真的很适合通勤',
					userName: '@地铁乘客A',
					likes: 76,
					coverUrl: '/static/index/community-4.jpg',
					url: '/pages/momentList/momentList',
					openType: 'navigate'
				},
				{
					id: 'community-5',
					title: '把喜欢的歌做成一张拼贴封面，分享给你们',
					userName: '@封面实验室',
					likes: 155,
					coverUrl: '/static/index/community-5.jpg',
					url: '/pages/momentList/momentList',
					openType: 'navigate'
				},
				{
					id: 'community-6',
					title: '最近循环最多的一首，像在下雨天慢慢发光',
					userName: '@雨后街灯',
					likes: 187,
					coverUrl: '/static/index/community-6.jpg',
					url: '/pages/momentList/momentList',
					openType: 'navigate'
				}
			];

			this.aiPool = [
				{
					id: 'ai-1',
					title: '海风俱乐部',
					artist: 'Sunset Radio',
					coverUrl: '/static/index/ai-1.jpg',
					tags: ['治愈', '城市感', '晚风'],
					scenes: ['下午', '夜晚'],
					baseHeat: 82
				},
				{
					id: 'ai-2',
					title: '慢慢靠近你',
					artist: 'Blue Paper',
					coverUrl: '/static/index/ai-2.jpg',
					tags: ['独立流行', '女声', '轻盈'],
					scenes: ['下午', '通勤'],
					baseHeat: 76
				},
				{
					id: 'ai-3',
					title: '霓虹便利店',
					artist: 'Sleep Walker',
					coverUrl: '/static/index/ai-3.jpg',
					tags: ['律动', '夜晚', '城市感'],
					scenes: ['夜晚', '深夜'],
					baseHeat: 88
				},
				{
					id: 'ai-4',
					title: '晴天慢热',
					artist: 'Cloud Tape',
					coverUrl: '/static/index/ai-4.jpg',
					tags: ['治愈', '清新', '通勤'],
					scenes: ['清晨', '下午', '通勤'],
					baseHeat: 74
				},
				{
					id: 'ai-5',
					title: '月台回声',
					artist: 'Metro Kid',
					coverUrl: '/static/index/ai-5.jpg',
					tags: ['通勤', '律动', '男声'],
					scenes: ['通勤', '夜晚'],
					baseHeat: 80
				},
				{
					id: 'ai-6',
					title: '橘色傍晚',
					artist: 'Summer Dots',
					coverUrl: '/static/index/ai-6.jpg',
					tags: ['晚风', '独立流行', '治愈'],
					scenes: ['下午', '夜晚'],
					baseHeat: 85
				}
			];
		},

		async tryCheckLogin() {
			try {
				let currentPage = this.getCurrentPage(getCurrentPages());
				let [tokenData, tokenError] = await httpUtils.postJson('/login/checkLoginToken', {}, currentPage);
				if (tokenError) {
					console.log('checkLoginToken error:', tokenError);
				}
			} catch (e) {
				console.log('checkLoginToken timeout or error:', e);
			}
		},

		async tryLoadRemoteSwiper() {
			try {
				let [data, error] = await httpUtils.postJson('/index/queryIndexSwiper', {});

				if (!error && data && data.body && data.body.length > 0) {
					this.swiperList = data.body.map((item, index) => {
						const fallback = this.swiperList[index] || {};
						return {
							id: item.momentVideoId || item.momentId || fallback.id || `remote-${index}`,
							coverUrl: item.coverUrl || fallback.coverUrl || this.fallbackCover,
							url: fallback.url || '/pages/videoList/videoList',
							openType: fallback.openType || 'navigate'
						};
					});
				}
			} catch (e) {
				console.log('queryIndexSwiper timeout or error:', e);
			}
		},

		async tryLoadRemoteIndexBlock() {
			try {
				let [data, error] = await httpUtils.postJson('/index/queryIndexBlock', {});

				if (error || !data || !data.body || data.body.length === 0) {
					return;
				}

				const blockList = data.body.slice().sort((a, b) => {
					return (a.sort || 0) - (b.sort || 0);
				});
				const navList = blockList
					.filter((item) => item.blockType === 'nav')
					.map((item, index) => this.normalizeNavBlock(item, index));
				const hotList = blockList
					.filter((item) => item.blockType === 'hot')
					.map((item, index) => this.normalizeHotBlock(item, index));
				const communityList = blockList
					.filter((item) => item.blockType === 'community')
					.map((item, index) => this.normalizeCommunityBlock(item, index));

				if (navList.length > 0) this.navList = navList;
				if (hotList.length > 0) this.hotList = hotList;
				if (communityList.length > 0) this.communityList = communityList;
			} catch (e) {
				console.log('queryIndexBlock timeout or error:', e);
			}
		},

		normalizeNavBlock(item, index) {
			const fallback = this.navList[index] || {};
			return {
				id: item.id || fallback.id || `nav-${index}`,
				name: item.name || item.title || fallback.name || '入口',
				icon: item.icon || fallback.icon || '♪',
				color: item.color || fallback.color || '#FFF1F0',
				url: item.url || fallback.url || '/pages/discover/discover',
				openType: item.openType || fallback.openType || 'navigate'
			};
		},

		normalizeHotBlock(item, index) {
			const fallback = this.hotList[index] || {};
			return {
				id: item.id || fallback.id || `hot-${index}`,
				title: item.title || item.name || fallback.title || '推荐内容',
				desc: item.desc || fallback.desc || '',
				coverUrl: item.coverUrl || fallback.coverUrl || this.fallbackCover,
				url: item.url || fallback.url || '/pages/videoList/videoList',
				openType: item.openType || fallback.openType || 'navigate'
			};
		},

		normalizeCommunityBlock(item, index) {
			const fallback = this.communityList[index] || {};
			return {
				id: item.id || fallback.id || `community-${index}`,
				title: item.title || fallback.title || '社区动态',
				userName: item.userName || fallback.userName || '@音乐社区',
				likes: item.likes || fallback.likes || 0,
				coverUrl: item.coverUrl || fallback.coverUrl || this.fallbackCover,
				url: item.url || fallback.url || '/pages/momentList/momentList',
				openType: item.openType || fallback.openType || 'navigate'
			};
		},

		async tryLoadRemoteRecommendation() {
			try {
				let [data, error] = await httpUtils.postJson('/recommend/queryMusicRecommend', {
					scene: this.getCurrentScene(),
					likedTags: this.userProfile.likedTags || [],
					preferredScenes: this.userProfile.preferredScenes || [],
					preferredArtists: this.userProfile.preferredArtists || [],
					size: 3
				});

				if (!error && data && data.body && data.body.length > 0) {
					this.aiRecommendList = data.body.map((item, index) => this.normalizeAiRecommendation(item, index));
					this.aiCursor = 0;
				}
			} catch (e) {
				console.log('queryMusicRecommend fallback to local list:', e);
			}
		},

		normalizeAiRecommendation(item, index) {
			return {
				id: item.id || `ai-remote-${index}`,
				title: item.title || '推荐歌曲',
				artist: item.artist || '社区音乐人',
				coverUrl: item.coverUrl || this.fallbackCover,
				tags: item.tags || [],
				scenes: item.scenes || [],
				score: item.score || 0,
				mainText: item.mainText || `基于你的近期红心，推荐《${item.title || '这首歌'}》`,
				subText: item.subText || '这首歌和你最近的听感偏好比较接近',
				reasonTrace: item.reasonTrace || '',
				modelVersion: item.modelVersion || ''
			};
		},

		buildAiRecommendation() {
			const currentScene = this.getCurrentScene();

			const scoredList = this.aiPool.map((song) => {
				let score = song.baseHeat || 0;
				let hitTags = [];

				(song.tags || []).forEach((tag) => {
					if (this.userProfile.likedTags.indexOf(tag) > -1) {
						score += 12;
						hitTags.push(tag);
					}
				});

				if ((song.scenes || []).indexOf(currentScene) > -1) {
					score += 18;
				}

				if (this.userProfile.preferredScenes.indexOf(currentScene) > -1) {
					score += 8;
				}

				const subText = this.buildLocalAiCopy(song, hitTags, currentScene);

				return {
					...song,
					score,
					mainText: `基于你的近期红心，推荐《${song.title}》`,
					subText
				};
			});

			scoredList.sort((a, b) => b.score - a.score);
			this.aiRecommendList = scoredList.slice(0, 3);
			this.aiCursor = 0;
		},

		buildLocalAiCopy(song, hitTags, scene) {
			if (hitTags.length >= 2) {
				return `你最近常听 ${hitTags[0]} 和 ${hitTags[1]} 风格，这首在 ${scene} 时段会特别对味`;
			}

			if (hitTags.length === 1) {
				return `你最近偏爱 ${hitTags[0]} 气质，这首歌的推进感很适合现在这个 ${scene}`;
			}

			if ((song.scenes || []).indexOf(scene) > -1) {
				return `它的氛围和 ${scene} 很搭，适合边走边听，情绪会慢慢沉进去`;
			}

			return '这首歌的律动和空间感很顺耳，适合你现在点开听一遍';
		},

		async tryUseAiCopy() {
			const current = this.currentAiCard;
			if (!current || !current.id) return;

			try {
				// 这里是“接 AI 但保证前端先能跑”的关键：
				// 后端没实现这个接口也没关系，会自动走上面的本地文案
				let [data, error] = await httpUtils.postJson('/recommend/queryAiReason', {
					title: current.title,
					artist: current.artist,
					scene: this.getCurrentScene(),
					tags: current.tags || [],
					likedTags: this.userProfile.likedTags || []
				});

				if (!error && data && data.body) {
					this.aiRecommendList = this.aiRecommendList.map((item, index) => {
						if (index === this.aiCursor) {
							return {
								...item,
								subText: data.body
							};
						}
						return item;
					});
				}
			} catch (e) {
				console.log('queryAiReason fallback to local copy:', e);
			}
		},

		changeAiBatch() {
			if (!this.aiRecommendList.length) return;

			this.aiCursor = (this.aiCursor + 1) % this.aiRecommendList.length;
			this.tryUseAiCopy();
		},

		playAiCard() {
			uni.showToast({
				title: `播放《${this.currentAiCard.title}》`,
				icon: 'none'
			});
		},

		goMore(type) {
			if (type === 'hot') {
				uni.navigateTo({
					url: '/pages/videoList/videoList'
				});
				return;
			}

			uni.navigateTo({
				url: '/pages/momentList/momentList'
			});
		},

		goPage(item) {
			if (!item || !item.url) {
				uni.showToast({
					title: '功能开发中',
					icon: 'none'
				});
				return;
			}

			if (item.openType === 'switchTab') {
				uni.switchTab({
					url: item.url
				});
				return;
			}

			uni.navigateTo({
				url: item.url
			});
		},

		getCurrentPage(pages) {
			if (!pages || !pages.length) return '/pages/index/index';
			const current = pages[pages.length - 1];
			return current.route ? `/${current.route}` : '/pages/index/index';
		},

		getCurrentScene() {
			const hour = new Date().getHours();

			if (hour >= 6 && hour < 11) return '清晨';
			if (hour >= 11 && hour < 18) return '下午';
			if (hour >= 18 && hour < 23) return '夜晚';
			return '深夜';
		},

		searchMe(e) {
			const keyword = e.detail.value;

			if (!keyword) {
				uni.showToast({
					title: '请输入关键词',
					icon: 'none'
				});
				return;
			}

			uni.showToast({
				title: `搜索：${keyword}`,
				icon: 'none'
			});
		}
	}
};
</script>

<style>
.container {
	position: relative;
	background: #f8f9fb;
	min-height: 100vh;
	padding: 0 30rpx;
	overflow: hidden;
}

.header-bg {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	height: 350rpx;
	background: linear-gradient(180deg, #e0eafc 0%, #f8f9fb 100%);
	z-index: 0;
}

.search-container {
	position: relative;
	padding-top: 20rpx;
	z-index: 1;
}

.search-bar {
	display: flex;
	align-items: center;
	background: #fff;
	height: 80rpx;
	border-radius: 40rpx;
	padding: 0 30rpx;
	box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.search-icon {
	width: 36rpx;
	height: 36rpx;
}

.search-input {
	flex: 1;
	font-size: 28rpx;
	margin-left: 20rpx;
}

.search-input-placeholder {
	color: #b7bcc8;
	font-size: 26rpx;
}

.swiper-wrapper {
	margin-top: 30rpx;
	position: relative;
	z-index: 1;
}

.swiper {
	height: 340rpx;
	border-radius: 24rpx;
	overflow: hidden;
	box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.08);
}

.swiper-item-box,
.swiper-image {
	width: 100%;
	height: 100%;
}

.swiper-empty {
	height: 340rpx;
	border-radius: 24rpx;
	background: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	color: #999;
	box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.08);
}

.section {
	margin-top: 44rpx;
	position: relative;
	z-index: 1;
}

.section-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 20rpx;
}

.section-title {
	font-size: 34rpx;
	font-weight: bold;
	color: #1a1a1a;
}

.section-more {
	font-size: 24rpx;
	color: #999;
}

.ai-section {
	margin-top: 40rpx;
}

.ai-title-box {
	display: flex;
	align-items: center;
}

.ai-tag {
	font-size: 18rpx;
	background: #000;
	color: #fff;
	padding: 2rpx 10rpx;
	border-radius: 20rpx;
	margin-left: 12rpx;
	text-transform: uppercase;
}

.ai-card {
	background: linear-gradient(135deg, #6e8efb 0%, #a777e3 100%);
	padding: 3rpx;
	border-radius: 24rpx;
}

.ai-card-content {
	background: #fff;
	border-radius: 22rpx;
	padding: 24rpx;
	display: flex;
	align-items: center;
}

.ai-avatar {
	width: 90rpx;
	height: 90rpx;
	border-radius: 16rpx;
	background: #eee;
	flex-shrink: 0;
}

.ai-info {
	flex: 1;
	margin-left: 20rpx;
	overflow: hidden;
}

.ai-main-text {
	font-size: 26rpx;
	color: #333;
	font-weight: bold;
	display: block;
	line-height: 1.5;
}

.ai-sub-text {
	font-size: 22rpx;
	color: #888;
	margin-top: 6rpx;
	display: block;
	line-height: 1.5;
}

.ai-meta {
	display: flex;
	align-items: center;
	margin-top: 10rpx;
	font-size: 20rpx;
	color: #999;
}

.ai-song-name {
	max-width: 220rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.ai-song-split {
	margin: 0 8rpx;
}

.ai-song-artist {
	max-width: 160rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.ai-play-btn {
	width: 60rpx;
	height: 60rpx;
	background: #f3f5fb;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	color: #6e8efb;
	font-size: 24rpx;
	flex-shrink: 0;
}

.nav-grid {
	display: flex;
	justify-content: space-between;
	padding: 30rpx 0 10rpx;
	position: relative;
	z-index: 1;
}

.nav-item {
	text-align: center;
	width: 25%;
}

.nav-icon-box {
	width: 96rpx;
	height: 96rpx;
	border-radius: 30rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 44rpx;
	margin: 0 auto 10rpx;
}

.nav-label {
	font-size: 24rpx;
	color: #444;
}

.scroll-h {
	white-space: nowrap;
	width: 100%;
}

.scroll-item {
	display: inline-block;
	width: 220rpx;
	margin-right: 20rpx;
	vertical-align: top;
}

.scroll-item-img {
	width: 220rpx;
	height: 220rpx;
	border-radius: 20rpx;
	background: #eee;
}

.scroll-item-title {
	font-size: 24rpx;
	color: #333;
	margin-top: 10rpx;
	line-height: 1.5;
	white-space: normal;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.scroll-item-desc {
	font-size: 20rpx;
	color: #999;
	margin-top: 6rpx;
	display: block;
}

.card-grid {
	display: flex;
	flex-wrap: wrap;
	justify-content: space-between;
}

.music-card {
	width: 335rpx;
	background: #fff;
	border-radius: 20rpx;
	margin-bottom: 20rpx;
	overflow: hidden;
	box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.04);
}

.card-cover {
	width: 100%;
	height: 200rpx;
	background: #eee;
}

.card-info {
	padding: 15rpx;
}

.card-title {
	font-size: 26rpx;
	color: #333;
	height: 72rpx;
	line-height: 1.45;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.card-bottom {
	display: flex;
	justify-content: space-between;
	margin-top: 10rpx;
	font-size: 20rpx;
	color: #bbb;
}

.footer-spacing {
	height: 100rpx;
}
</style>
