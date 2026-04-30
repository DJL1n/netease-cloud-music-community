<template>
	<view class="city-select-container">
		<city-select 
			v-if="obtainCitys.length > 0"
			ref="citys"
			:formatName="formatName" 
			:obtainCitys="obtainCitys" 
			:isSearch="true" 
			@cityClick="cityClick"
		></city-select>
		
		<view class="loading-placeholder" v-else-if="loading">
			<text>正在获取城市列表...</text>
		</view>
	</view>
</template>

<script>
	import citySelect from '@/components/city-select/city-select.vue'
	import httpUtils from '../../common/util/httpUtils.js';

	export default {
		components: {
			citySelect
		},
		data() {
			return {
				formatName: 'name',
				obtainCitys: [],
				loading: false
			}
		},
		async onLoad() {
			await this.fetchCityData();
		},
		methods: {
			// 加载城市数据
			async fetchCityData() {
				this.loading = true;
				uni.showLoading({
					title: '加载中...',
					mask: true
				});

				try {
					let [cityData] = await httpUtils.postJson("/setting/queryCity", {});
					if (cityData && cityData.body) {
						this.obtainCitys = cityData.body;
					} else {
						uni.showToast({
							title: '暂无城市数据',
							icon: 'none'
						});
					}
				} catch (e) {
					console.error("获取城市列表失败:", e);
					uni.showToast({
						title: '网络请求失败',
						icon: 'none'
					});
				} finally {
					this.loading = false;
					uni.hideLoading();
				}
			},

			// 点击选择城市
			async cityClick(item) {
				uni.showLoading({
					title: '设置中...',
					mask: true
				});
				
				try {
					await httpUtils.postJson("/user/updateUserInfo", {
						cityId: item.id
					});
					
					// 提示成功并返回
					uni.showToast({
						title: '切换城市成功',
						icon: 'success',
						duration: 1000
					});
					
					// 延迟返回，让用户看到成功提示
					setTimeout(() => {
						uni.navigateBack({
							delta: 1
						});
					}, 1000);
					
				} catch (e) {
					uni.showToast({
						title: '设置失败',
						icon: 'none'
					});
				} finally {
					uni.hideLoading();
				}
			}
		}
	}
</script>

<style>
	/* 统一页面背景色，避免深浅不一 */
	page {
		background-color: #f8f9fb;
		height: 100%;
	}

	.city-select-container {
		width: 100%;
		height: 100%;
	}

	.loading-placeholder {
		display: flex;
		justify-content: center;
		align-items: center;
		padding-top: 300rpx;
		font-size: 28rpx;
		color: #999;
	}
</style>