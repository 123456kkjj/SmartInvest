<template>
  <div class="history-box border-box fx-c">
    <div class="top">
      <div class="item">
        <img src="../images/history-icon.png" />
        <span>历史记录</span>
      </div>
      <div class="item close" @click="emits('handleCloseHistory')">
        <span class="close-text">收起</span>
        <img src="../images/close-icon.png" class="close-icon" />
      </div>
    </div>
    <div class="input-line fx ac">
      <div class="input-box">
        <img src="../images/search.png" class="search-icon" @click="handleChangeSearch" />
        <input v-model="historyInput" type="text" placeholder="搜索历史记录" @keyup.enter="handleChangeSearch" />
        <img src="../images/clear-input.png" class="clear-icon" @click="historyInput = ''" />
      </div>
    </div>
    <div
      class="history-main fx-1"
      v-if="dayArr.length || weekArr.length || totalArr.length"
    >
      <div class="day-items items" v-if="dayArr.length">
        <p class="title fx ac">当天</p>
        <div class="con">
          <div
            v-for="(item, idx) in dayArr"
            :key="idx"
            @click="handleClickItem(item.chatNo)"
            :class="{ active: curChatNo === item.chatNo }"
            class="con-items fx ac"
          >
            <span class="text-ellipsis fx-1">{{ item.question }}</span>
            <div class="line-icon">
              <img
                src="../images/line-delete.png" 
                :class="{ 'should-show': curChatNo === item.chatNo }"
                @click.stop="handleDeleteRecordId('today', item.id)"
              />
              <img
                src="../images/share.png" 
              />
            </div>
          </div>
        </div>
      </div>
      <div class="items" v-if="weekArr.length">
        <p class="title fx ac">近一周</p>
        <div class="con">
          <div
            v-for="(item, idx) in weekArr"
            :key="idx"
            @click="handleClickItem(item.chatNo)"
            :class="{ active: curChatNo === item.chatNo }"
            class="con-items fx ac"
          >
            <span class="text-ellipsis fx-1">{{ item.question }}</span>
            <div class="line-icon">
              <img
                src="../images/line-delete.png" 
                :class="{ 'should-show': curChatNo === item.chatNo }"
                @click.stop="handleDeleteRecordId('pastWeek', item.id)"
              />
              <img
                src="../images/share.png" 
              />
            </div>
          </div>
        </div>
      </div>
      <div class="items" v-if="totalArr.length">
        <p class="title fx ac">全部</p>
        <div class="con" v-if="totalArr.length">
          <div
            v-for="(item, idx) in totalArr"
            :key="idx"
            @click="handleClickItem(item.chatNo)"
            :class="{ active: curChatNo === item.chatNo }"
            class="con-items fx ac"
          >
            <span class="text-ellipsis fx-1">{{ item.question }}</span>
            <div class="line-icon">
              <img
                src="../images/line-delete.png" 
                :class="{ 'should-show': curChatNo === item.chatNo }"
                @click.stop="handleDeleteRecordId('total', item.id)"
              />
              <img
                src="../images/share.png" 
              />
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 暂无数据 -->
    <div
      class="history-main fx-1 nodata fx-c jc ac"
      v-if="!dayArr.length && !weekArr.length && !totalArr.length"
    >
      <div class="nodata-img"></div>
      <span class="text">暂无数据</span>
    </div>
  </div>
</template>

<script setup>
import {
  ref,
  defineProps,
  watch,
  defineEmits,
  defineExpose,
  computed,
} from "vue";
import dayjs from "dayjs";
import { ElMessageBox, ElMessage } from "element-plus";
import { historyPageQuery, deleteRecordId } from "./../api/index";

const props = defineProps({
  currentModelDataId: Number,
  currentChatNo: String,
});
const emits = defineEmits([
  "getHistoryDetailChatNo",
  "handleCloseHistory",
  "clearChatData",
]);

const curChatNo = ref(props.currentChatNo);
const handleClickItem = (chatNo) => {
  curChatNo.value = chatNo;
  emits("getHistoryDetailChatNo", chatNo);
};

//获取历史记录
const historyInput = ref("");
const dayArr = ref([]);
const weekArr = ref([]);
const totalArr = ref([]);
const getHistoryPageQuery = (type) => {
  let startTime = "";
  let endTime = "";
  if (type === "today") {
    startTime = dayjs().startOf("day").format("YYYY-MM-DD HH:mm:ss");
    endTime = dayjs().endOf("day").format("YYYY-MM-DD HH:mm:ss");
  } else if (type === "pastWeek") {
    startTime = dayjs()
      .subtract(7, "day")
      .startOf("day")
      .format("YYYY-MM-DD HH:mm:ss");
    endTime = dayjs()
      .subtract(1, "day")
      .endOf("day")
      .format("YYYY-MM-DD HH:mm:ss");
  } else {
    startTime = "";
    endTime = dayjs()
      .subtract(8, "day")
      .endOf("day")
      .format("YYYY-MM-DD HH:mm:ss");
  }
  const params = {
    modelId: props.currentModelDataId,
    userId: localStorage.getItem("userId"),
    chatNo: "",
    question: historyInput.value,
    feedbackResult: "",
    startTime: startTime,
    endTime: endTime,
    pageSize: -1,
    pageNo: 1,
    first: true,
  };
  historyPageQuery(params).then((res) => {
    if (type === "today") {
      dayArr.value = []
      dayArr.value = res.records;
    } else if (type === "pastWeek") {
      weekArr.value = []
      weekArr.value = res.records;
    } else {
      totalArr.value = []
      totalArr.value = res.records;
    }
  });
};

// 搜索历史记录
const handleChangeSearch = () => {
  getHistoryPageQuery("today");
  getHistoryPageQuery("pastWeek");
  getHistoryPageQuery(); //全部
};
//删除历史记录
const handleDeleteRecordId = (type, id) => {
  ElMessageBox.confirm("确定删除历史对话吗", "提示").then(() => {
    deleteRecordId(id).then((res) => {
      if (res.code === 200) {
        ElMessage.success("删除成功");
        if (type === "today") {
          getHistoryPageQuery("today");
        } else if (type === "pastWeek") {
          getHistoryPageQuery("pastWeek");
        } else {
          getHistoryPageQuery(); //全部
        }
        // emits("clearChatData");
      } else {
        ElMessage.error("删除失败");
      }
    });
  });
};

const clearChatNo = () => {
  curChatNo.value = "";
};

watch(
  () => props.currentModelDataId,
  () => {
    getHistoryPageQuery("today");
    getHistoryPageQuery("pastWeek");
    getHistoryPageQuery(); //全部
  },
  {
    immediate: true,
  }
);
watch(
  () => props.currentChatNo,
  (newValue) => {
    curChatNo.value = newValue;
  }
);

defineExpose({
  getHistoryPageQuery,
  clearChatNo,
});
</script>

<style lang="scss" scoped>
.border-box {
  box-sizing: border-box;
}
.fx {
  display: flex;
}
.fx-c {
  display: flex;
  flex-direction: column;
}
.jc {
  justify-content: center;
}
.ac {
  align-items: center;
}
.fx-1 {
  flex: 1;
}
.text-ellipsis {
  overflow: hidden; /*内容超出后隐藏*/
  text-overflow: ellipsis; /* 超出内容显示为省略号 */
  white-space: nowrap; /* 文本不进行换行 */
}
.search-btn {
  margin-left: 10px;
  height: 26px;
  margin-top: 10px;
}
.history-box {
  width: 280px;
  background: #ffffff;
  padding: 16px 8px;
  height: 100%;
  background-image: url("../images/history-bg.png");
  background-size: 100% 100%;
}
.top {
  font-family: PingFangSC, PingFang SC;
  font-size: 16px;
  color: #1D2129;
  margin-bottom: 13px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 8px;
  .item{
    display: flex;
    align-items: center;
  }
  img{
    margin-right: 8px;
    width: 14px;
    height: 14px;
  }
  .close{
    cursor: pointer;
  }
  .close-text{
    font-family: PingFangSC, PingFang SC;
    font-size: 16px;
    color: #066CF8;
  }
  .close-icon{
    width: 16px;
    height: 16px;
    margin-left: 4px;
  }
}
.input-line{
  padding: 0 8px;
}
.input-box{
  background: rgba(255,255,255,0.5);
  border-radius: 4px;
  border: 1px solid #FFFFFF;
  display: flex;
  align-items: center;
  padding: 9px 8px;
  img{
    width: 20px;
    height: 20px;
  }
  input{
    width: 100%;
    flex: 1;
    font-size: 16px;
    padding-block: 0;
    background: transparent;
    -webkit-appearance: none;
    -moz-appearance: none;
    -ms-appearance: none;
    -o-appearance: none;
    appearance: none;
    border: none;
    outline: none;
  }
  .search-icon{
    margin-right: 8px;
  }
  .clear-icon{
    margin-left: 8px;
    padding-left: 8px;
    border-left: 1px solid #8897B7;
  }
}
.history-main {
  margin-top: 12px;
  margin-bottom: 6px;
  overflow-x: hidden;
  overflow-y: auto;
  .title {
    padding: 0 8px;
    padding-top: 16px;
    font-family: PingFangSC, PingFang SC; 
    font-size: 15px;
    color: #1D2129;
    font-weight: 500;
    .circle {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background-color: #266fe8;
      margin-right: 8px;
    }
  }
  .con {
    .con-items{
      padding: 8px;
      background: transparent;
      border-radius: 4px;
      border: 1px solid transparent;
      font-family: PingFangSC-Regular;
      font-size: 15px;
      color: #303133;
      cursor: pointer;
      display: flex;
      justify-content: space-between;
      align-items: center;
      img{
        width: 16px;
        height: 16px;
        margin-left: 8px;
      }
      &.active,
      .line-icon {
        // display: none;
        &.should-show {
          display: block;
        }
      }
    }
    .con-items:hover {
      background: rgba(255,255,255,0.2);
      border-radius: 4px;
      border: 1px solid rgba(255,255,255,0.5);
    }
    .con-items:hover .line-icon {
      display: block;
    }
  }
}
.input-search {
  margin-top: 10px;
}
.delete {
  padding-left: 8px;
}
.nodata {
  .nodata-img {
    width: 260px;
    height: 192px;
    background-image: url("@/assets/images/echarts/nodata-big.png");
    background-size: 100% 100%;
  }
  .text {
    font-family: PingFangSC-Regular;
    font-size: 16px;
    color: #303133;
    line-height: 50px;
  }
}
.close-arrow {
  cursor: pointer;
  width: 36px;
  height: 36px;
  background: #ffffff;
  box-shadow: 0px 4px 10px 0px rgba(176, 179, 187, 0.44);
  border-radius: 50%;
}
</style>
