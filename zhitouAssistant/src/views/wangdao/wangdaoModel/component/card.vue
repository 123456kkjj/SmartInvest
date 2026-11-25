<template>
  <div class="card-box">
    <div class="card rowFlex" :class="[noBackground && 'no-background']">
      <div
        v-for="item in cardData"
        :key="item.id"
        @click="goChat(item)"
        class="card-item rowFlex"
      >
        <img :src="item.webIcon" style="width: 48px; height: 48px" />
        <div>
          <div class="title">{{ item.modelName }}</div>
          <div class="card-cont" :title="item.modelDesc">
            {{ item.modelDesc }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter } from "vue-router";
export default {
  props: {
    cardData: {
      type: Array,
    },
    noBackground: {
      type: Boolean,
      default: false,
    },
  },
  setup(props, { emit }) {
    const router = useRouter();
    const goChat = (data) => {
      //暂定
      if (data.modelType == 6 || data.modelName == "公文写作助手") {
        localStorage.setItem(
          "chatQuery",
          JSON.stringify({
            modelData: data,
          })
        );
        data.useType = 1;
        router.push({ path: "/outline" });
        return;
      }
      if (data.modelName == "银行智能客服") {
        data.useType = 1;
      }
      if (data.useType == 1) {
        const query = {
          modelData: data,
        };
        localStorage.setItem("chatQuery", JSON.stringify(query));
        if (data.modelType === 7) {
          router.push({ path: "/ui-wenda" });
        } else {
          router.push({ path: "/modelTalk" });
        }
        emit("update:cardData", []);
      } else if (data.useType == 2) {
        window.open(data.modelUrl);
      }
    };
    return {
      router,
      goChat,
    };
  },
};
</script>

<style lang="scss" scoped>
.card-box {
  padding-bottom: 150px;
}
.card {
  width: 100%;
  padding: 16px;
  flex-wrap: wrap;
  width: 850px;
  min-height: 0;
  max-height: 650px;
  overflow: scroll;
  align-items: flex-start;
  background: rgba(255, 255, 255, 0.5);
  &.no-background {
    background: none;
  }
  .card-item {
    background: #ebf2ff;
    width: 250px;
    height: 64px;
    font-size: 13px;
    font-family: PingFangSC-Regular, PingFang SC;
    font-weight: 400;
    color: #666666;
    margin: 4px;
    align-items: center;
    padding: 12px;
    cursor: pointer;
    .card-cont {
      width: 172px;
      height: 34px;
      line-height: 17px;
      font-size: 13px;
      font-family: PingFangSC-Regular, PingFang SC;
      -webkit-line-clamp: 2; //设置几行
      display: -webkit-box; //设置为伸缩盒弹性盒子展示
      overflow: hidden; //超出隐藏
      text-overflow: ellipsis; //设置超出部分以省略号展示
      -webkit-box-orient: vertical; //伸缩盒弹性盒子的排列方式
    }
    .title {
      font-size: 15px;
      font-family: PingFangSC-Medium, PingFang SC;
      font-weight: 500;
      color: #000000;
    }
    img {
      margin-right: 10px;
    }
  }
}
</style>
