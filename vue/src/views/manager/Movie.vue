<template>
  <div>
    <div class="search">
      <el-input
        placeholder="请输入电影名称进行查询"
        style="width: 200px"
        v-model="name"
      ></el-input>
      <el-button type="info" plain style="margin-left: 10px" @click="load(1)"
        >查询</el-button
      >
      <el-button type="warning" plain style="margin-left: 10px" @click="reset"
        >重置</el-button
      >
    </div>

    <div class="operation">
      <el-button
        type="primary"
        v-if="user.role === 'DIRECTOR' || user.role === 'ADMIN'"
        plain
        @click="handleAdd"
        >上传电影信息</el-button
      >
      <el-button type="danger" plain @click="delBatch">批量删除</el-button>
    </div>

    <div class="table">
      <el-table
        :data="tableData"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column
          type="selection"
          width="55"
          align="center"
        ></el-table-column>
        <el-table-column label="电影主图">
          <template v-slot="scope">
            <div style="display: flex; align-items: center">
              <el-image
                style="width: 40px; height: 40px"
                v-if="scope.row.img"
                :src="scope.row.img"
                :preview-src-list="[scope.row.img]"
              ></el-image>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="name"
          label="电影名称"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column
          prop="typeName"
          label="电影分类"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column prop="description" label="电影详情">
          <template slot-scope="scope">
            <el-button type="success" @click="viewEditor(scope.row)"
              >查看详情</el-button
            >
          </template>
        </el-table-column>
        <el-table-column label="电影成绩">
          <template v-slot="scope">
            <el-button type="success" @click="viewAchieve(scope.row)"
              >查看成绩</el-button
            >
          </template>
        </el-table-column>
        <el-table-column
          prop="directorName"
          v-if="user.role === 'ADMIN'"
          label="所属导演"
          show-overflow-tooltip
        ></el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template v-slot="scope">
            <el-button
              plain
              v-if="user.role === 'DIRECTOR' || user.role === 'ADMIN'"
              type="primary"
              @click="handleEdit(scope.row)"
              size="mini"
              >编辑</el-button
            >
            <el-button
              plain
              type="danger"
              size="mini"
              @click="del(scope.row.id)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          background
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-sizes="[5, 10, 20]"
          :page-size="pageSize"
          layout="total, prev, pager, next"
          :total="total"
        >
        </el-pagination>
      </div>
    </div>

    <el-dialog
      title="信息"
      :visible.sync="formVisible"
      width="40%"
      :close-on-click-modal="false"
      destroy-on-close
      @close="cancel"
    >
      <el-form
        label-width="100px"
        style="padding-right: 50px"
        :model="form"
        :rules="rules"
        ref="formRef"
      >
        <el-form-item label="电影主图">
          <el-upload
            class="avatar-uploader"
            :action="$baseUrl + '/files/upload'"
            :headers="{ token: user.token }"
            list-type="picture"
            :on-success="handleAvatarSuccess"
          >
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item prop="name" label="电影名称">
          <el-input v-model="form.name" autocomplete="off"></el-input>
        </el-form-item>
        <!-- 新增：管理员专属 - 导演选择下拉框 -->
        <el-form-item
          prop="directorId"
          label="所属导演"
          v-if="user.role === 'ADMIN'"
        >
          <el-select
            v-model="form.directorId"
            placeholder="请选择导演"
            style="width: 100%"
          >
            <el-option
              v-for="item in directorData"
              :label="item.name"
              :value="item.id"
              :key="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="intro" label="电影简介">
          <el-input v-model="form.intro" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="language" label="电影语种">
          <el-input v-model="form.language" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="time" label="电影时长">
          <el-input
            v-model="form.time"
            title="请输入格式如：1小时30分钟"
            autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item prop="country" label="发行地区">
          <el-input v-model="form.country" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item prop="actor" label="演员表">
          <el-input
            v-model="form.actor"
            title="请输入格式如：张三/李四/Mary Jane/..."
            autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item prop="date" label="发行日期">
          <el-input
            v-model="form.date"
            title="请输入格式如：1989-12-13"
            autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item prop="typeId" label="电影分类">
          <el-select
            v-model="form.typeId"
            placeholder="请选择分类"
            style="width: 100%"
          >
            <el-option
              v-for="item in typeData"
              :label="item.name"
              :value="item.id"
              :key="item.id"
            ></el-option>
          </el-select>
        </el-form-item>

        <el-form-item prop="description" label="电影介绍">
          <div id="editor" style="width: 100%"></div>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog title="电影详情" :visible.sync="editorVisible" width="50%">
      <p style="font-size: 16px">电影简介：{{ detailRow.intro }}</p>
      <p style="font-size: 16px">演职员表：{{ detailRow.actor }}</p>
      <p style="font-size: 16px">电影时长：{{ detailRow.time }}</p>
      <p style="font-size: 16px">电影语种：{{ detailRow.language }}</p>
      <p style="font-size: 16px">发行国家：{{ detailRow.country }}</p>
      <p style="font-size: 16px">发行日期：{{ detailRow.date }}</p>
      <!-- 新增：详情页显示导演名称 -->
      <p v-if="detailRow.directorName" style="font-size: 16px">
        所属导演：{{ detailRow.directorName }}
      </p>
      <p style="font-size: 16px">详细信息：</p>
      <div
        v-html="detailRow.description"
        class="w-e-text"
        style="font-size: 16px; margin-top: -10px"
      ></div>
    </el-dialog>
    <el-dialog title="电影成绩" :visible.sync="achieveVisible" width="50%">
      <p style="font-size: 16px">电影观看量：{{ achieveRow.count }}</p>
      <p style="font-size: 16px">电影评分：{{ achieveRow.score }}</p>
      <p style="font-size: 16px">评分人数：{{ achieveRow.number }}</p>
    </el-dialog>
  </div>
</template>

<script>
import E from 'wangeditor'

let editor
function initWangEditor(content) {
  setTimeout(() => {
    if (!editor) {
      editor = new E('#editor')
      editor.config.placeholder = '请输入内容'
      editor.config.uploadFileName = 'file'
      editor.config.uploadImgServer = 'http://localhost:9090/files/wang/upload'
      editor.create()
    }
    editor.txt.html(content)
  }, 0)
}

export default {
  name: 'Movie',
  data() {
    return {
      tableData: [], // 所有的数据
      pageNum: 1, // 当前的页码
      pageSize: 10, // 每页显示的个数
      total: 0,
      name: null,
      formVisible: false,
      editorVisible: false,
      achieveVisible: false,
      form: {},
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      rules: {
        name: [{ required: true, message: '请输入电影名称', trigger: 'blur' }],
        img: [{ required: true, message: '请上传电影主图', trigger: 'blur' }],
        typeId: [
          { required: true, message: '请选择电影分类', trigger: 'blur' },
        ], // 修正：原type改为typeId
        intro: [{ required: true, message: '请填写电影简介', trigger: 'blur' }],
        // 新增：管理员必填导演校验
        directorId: [
          {
            required: true,
            message: '请选择所属导演',
            trigger: 'blur',
            // 仅管理员角色生效
            validator: (rule, value, callback) => {
              if (this.user.role !== 'ADMIN') {
                callback()
                return
              }
              if (!value) {
                callback(new Error('请选择所属导演'))
              } else {
                callback()
              }
            },
          },
        ],
      },
      ids: [],
      typeData: [],
      // 新增：存储导演列表数据
      directorData: [],
      detailRow: {},
      achieveRow: {},
    }
  },
  created() {
    this.load(1)
    this.loadType()
    // 新增：加载导演列表（所有角色都加载，仅管理员显示）
    this.loadDirector()
  },
  methods: {
    // 新增：加载导演列表
    loadDirector() {
      this.$request.get('/director/selectAll').then((res) => {
        if (res.code === '200') {
          // 过滤出审核通过的导演（可选，根据业务需求）
          this.directorData = res.data.filter(
            (item) => item.status === '审核通过',
          )
        } else {
          this.$message.error(res.msg || '加载导演列表失败')
        }
      })
    },
    loadType() {
      this.$request.get('/type/selectAll').then((res) => {
        if (res.code === '200') {
          this.typeData = res.data
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    handleAdd() {
      // 新增数据
      if ('审核通过' !== this.user.status && this.user.role !== 'ADMIN') {
        this.$message.warning('您的账号尚未审核通过，暂不允许上传电影信息')
        return
      }
      initWangEditor('')
      this.form = {} // 新增数据的时候清空数据
      // 新增：导演角色自动填充当前用户为导演（可选）
      if (this.user.role === 'DIRECTOR') {
        this.form.directorId = this.user.id
        this.form.directorName = this.user.name
      }
      this.formVisible = true // 打开弹窗
    },
    handleEdit(row) {
      // 编辑数据
      this.form = JSON.parse(JSON.stringify(row)) // 给form对象赋值  注意要深拷贝数据
      initWangEditor(this.form.description || '')
      this.formVisible = true // 打开弹窗
    },
    viewEditor(row) {
      this.detailRow = row
      this.editorVisible = true
    },
    viewAchieve(row) {
      this.achieveRow = row
      this.achieveVisible = true
    },
    cancel() {
      this.formVisible = false
      location.href = '/movie'
    },
    save() {
      // 保存按钮触发的逻辑  它会触发新增或者更新
      this.$refs.formRef.validate((valid) => {
        if (valid) {
          this.form.description = editor.txt.html()
          // 新增：导演角色自动设置当前用户为导演
          if (this.user.role === 'DIRECTOR' && !this.form.directorId) {
            this.form.directorId = this.user.id
            this.form.directorName = this.user.name
          }
          this.$request({
            url: this.form.id ? '/movie/update' : '/movie/add',
            method: this.form.id ? 'PUT' : 'POST',
            data: this.form,
          }).then((res) => {
            if (res.code === '200') {
              // 表示成功保存
              this.$message.success('保存成功')
              this.formVisible = false
              location.href = '/movie'
            } else {
              this.$message.error(res.msg) // 弹出错误的信息
            }
          })
        }
      })
    },
    del(id) {
      // 单个删除
      this.$confirm('您确定删除吗？', '确认删除', { type: 'warning' })
        .then((response) => {
          this.$request.delete('/movie/delete/' + id).then((res) => {
            if (res.code === '200') {
              // 表示操作成功
              this.$message.success('操作成功')
              this.load(1)
            } else {
              this.$message.error(res.msg) // 弹出错误的信息
            }
          })
        })
        .catch(() => {})
    },
    handleSelectionChange(rows) {
      // 当前选中的所有的行数据
      this.ids = rows.map((v) => v.id) //  [1,2]
    },
    delBatch() {
      // 批量删除
      if (!this.ids.length) {
        this.$message.warning('请选择数据')
        return
      }
      this.$confirm('您确定批量删除这些数据吗？', '确认删除', {
        type: 'warning',
      })
        .then((response) => {
          this.$request
            .delete('/movie/delete/batch', { data: this.ids })
            .then((res) => {
              if (res.code === '200') {
                // 表示操作成功
                this.$message.success('操作成功')
                this.load(1)
              } else {
                this.$message.error(res.msg) // 弹出错误的信息
              }
            })
        })
        .catch(() => {})
    },
    load(pageNum) {
      // 分页查询
      if (pageNum) this.pageNum = pageNum
      this.$request
        .get('/movie/selectPage', {
          params: {
            pageNum: this.pageNum,
            pageSize: this.pageSize,
            name: this.name,
          },
        })
        .then((res) => {
          this.tableData = res.data?.list
          this.total = res.data?.total
        })
    },
    reset() {
      this.name = null
      this.load(1)
    },
    handleCurrentChange(pageNum) {
      this.load(pageNum)
    },
    handleAvatarSuccess(response, file, fileList) {
      this.form.img = response.data
    },
  },
}
</script>

<style scoped></style>
