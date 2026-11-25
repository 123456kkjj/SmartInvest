<template>
  <div class="chat-box">
    <div class="avatar">
      <img :src="defaultModelData.webIcon" :alt="defaultModelData.modelName"/>
    </div>
    <div class="chat-con">{{defaultModelData.welcome}}</div>
  </div>
</template>

<script>
export default {
    props:{
        defaultModelData:{
            type:Object
        },
        
    }
};
</script>

<style lang="scss" scoped>
.chat-box {
  width: 100%;
  margin-top: 30px;
  display: flex;
  .avatar {
    width: 40px;
    height: 40px;
      img{
          width: 100%;
          height: 100%;
          border-radius: 50%;
      }
  }
  .chat-con {
    width: 95%;
    height: 72px;
    margin-left: 8px;
    background: url("@/assets/img/wangdaomodel/chat-bg.png");
    background-size: cover;
    padding-left: 30px;
    padding-top: 20px;
    font-size: 18px;
    color: #5f7fb9;
    border-radius: 2px;
    font-size: 15px;
    font-weight: 400;
    font-family: 'PingFangSC-Regular', 'Microsoft YaHei', 'Helvetica Neue', 'Hiragino Sans GB','SimHei', 'Arial', sans-serif;
    color: #384D6B;
  }
}
</style>