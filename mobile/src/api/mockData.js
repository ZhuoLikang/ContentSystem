// 模拟数据 - 模拟嵌套文件夹结构
const mockData = {
  root: {
    id: 'root',
    name: '知识库',
    type: 'folder',
    children: [
      {
        id: 'folder-1',
        name: '前端开发',
        type: 'folder',
        children: [
          {
            id: 'folder-1-1',
            name: 'Vue3 教程',
            type: 'folder',
            children: [
              {
                id: 'content-1',
                name: 'Vue3 快速入门',
                type: 'content',
                title: 'Vue3 快速入门指南',
                document: '<h2>Vue3 快速入门</h2><p>Vue 3 是 Vue.js 的最新主要版本，相比 Vue 2 有很多重大的改进。</p><h3>主要特性</h3><ul><li>更快的虚拟 DOM</li><li>改进的 TypeScript 支持</li><li>新的组合式 API</li><li>更好的性能</li></ul><h3>创建项目</h3><p>使用以下命令创建一个新的 Vue 3 项目：</p><pre><code>npm create vue@latest</code></pre><p>或者使用 Vite：</p><pre><code>npm create vite@latest my-vue-app -- --template vue</code></pre><h3>组合式 API</h3><p>Vue 3 引入了组合式 API，这是它最重要的新特性：</p><pre><code>const count = ref(0)\nfunction increment() {\n  count.value++\n}</code></pre>',
                video: 'https://www.w3schools.com/html/mov_bbb.mp4',
                videoPoster: '',
                createTime: '2024-01-15 10:30',
                updateTime: '2024-01-20 14:20'
              },
              {
                id: 'content-2',
                name: 'Vue3 组件通信',
                type: 'content',
                title: 'Vue3 组件通信详解',
                document: '<h2>Vue3 组件通信</h2><p>组件通信是 Vue 开发中的核心概念，Vue3 提供了多种方式进行组件间通信。</p><h3>Props 和 Emit</h3><p>父子组件通信的最基本方式：</p><pre><code>// 父组件\n&lt;ChildComponent :msg="message" @update="handleUpdate" /&gt;\n\n// 子组件\nconst props = defineProps([\'msg\'])\nconst emit = defineEmits([\'update\'])</code></pre><h3>Provide 和 Inject</h3><p>用于祖先组件向后代组件传递数据：</p><pre><code>// 祖先组件\nprovide(\'theme\', \'dark\')\n\n// 后代组件\nconst theme = inject(\'theme\')</code></pre><h3>Pinia 状态管理</h3><p>Pinia 是 Vue 官方推荐的状态管理库：</p><pre><code>import { defineStore } from \'pinia\'\nconst useStore = defineStore(\'main\', {\n  state: () => ({ count: 0 }),\n  actions: {\n    increment() {\n      this.count++\n    }\n  }\n})</code></pre>',
                video: 'https://www.w3schools.com/html/mov_bbb.mp4',
                videoPoster: '',
                createTime: '2024-01-18 09:00',
                updateTime: '2024-01-22 16:30'
              }
            ]
          },
          {
            id: 'folder-1-2',
            name: 'React 教程',
            type: 'folder',
            children: [
              {
                id: 'content-3',
                name: 'React Hooks 完全指南',
                type: 'content',
                title: 'React Hooks 完全指南',
                document: '<h2>React Hooks 完全指南</h2><p>Hooks 是 React 16.8 引入的新特性，它让你可以在不编写 class 的情况下使用 state 和其他 React 特性。</p><h3>useState</h3><p>useState 是最基本的 Hook，用于在函数组件中添加 state：</p><pre><code>const [count, setCount] = useState(0)</code></pre><h3>useEffect</h3><p>useEffect 用于处理副作用，如数据获取、订阅等：</p><pre><code>useEffect(() => {\n  document.title = `Count: ${count}`\n  return () => {\n    // 清理工作\n  }\n}, [count])</code></pre><h3>useCallback 和 useMemo</h3><p>这两个 Hook 用于优化性能：</p><pre><code>const memoizedCallback = useCallback(() => {\n  doSomething(a, b)\n}, [a, b])\n\nconst memoizedValue = useMemo(() => computeExpensiveValue(a, b), [a, b])</code></pre>',
                video: '',
                createTime: '2024-02-01 11:00',
                updateTime: '2024-02-05 10:15'
              }
            ]
          }
        ]
      },
      {
        id: 'folder-2',
        name: '后端开发',
        type: 'folder',
        children: [
          {
            id: 'folder-2-1',
            name: 'Node.js 进阶',
            type: 'folder',
            children: [
              {
                id: 'content-4',
                name: 'Node.js 异步编程',
                type: 'content',
                title: 'Node.js 异步编程详解',
                document: '<h2>Node.js 异步编程</h2><p>Node.js 是非阻塞 I/O 模型，理解异步编程对于 Node.js 开发至关重要。</p><h3>回调函数</h3><p>传统的异步处理方式：</p><pre><code>fs.readFile(\'file.txt\', \'utf8\', (err, data) => {\n  if (err) throw err\n  console.log(data)\n})</code></pre><h3>Promise</h3><p>Promise 提供了更好的异步处理方式：</p><pre><code>const readFile = (filename) => {\n  return new Promise((resolve, reject) => {\n    fs.readFile(filename, \'utf8\', (err, data) => {\n      if (err) reject(err)\n      else resolve(data)\n    })\n  })\n}</code></pre><h3>async/await</h3><p>async/await 让异步代码看起来像同步代码：</p><pre><code>async function main() {\n  const data = await readFile(\'file.txt\')\n  console.log(data)\n}</code></pre>',
                video: 'https://www.w3schools.com/html/mov_bbb.mp4',
                videoPoster: '',
                createTime: '2024-02-10 08:30',
                updateTime: '2024-02-12 15:45'
              }
            ]
          },
          {
            id: 'folder-2-2',
            name: 'Python Flask',
            type: 'folder',
            children: [
              {
                id: 'content-5',
                name: 'Flask 快速入门',
                type: 'content',
                title: 'Flask 快速入门',
                document: '<h2>Flask 快速入门</h2><p>Flask 是一个轻量级的 Python Web 框架，易于学习和使用。</p><h3>基本示例</h3><pre><code>from flask import Flask\napp = Flask(__name__)\n\n@app.route(\'/\')\ndef hello():\n    return \'Hello, World!\'\n\nif __name__ == \'__main__\':\n    app.run(debug=True)</code></pre><h3>路由和视图函数</h3><pre><code>@app.route(\'/user/&lt;username&gt;\')\ndef show_user_profile(username):\n    return f\'User: {username}\'</code></pre><h3>模板渲染</h3><pre><code>from flask import render_template\n\n@app.route(\'/hello/&lt;name&gt;\')\ndef hello(name=None):\n    return render_template(\'hello.html\', name=name)</code></pre>',
                video: '',
                createTime: '2024-02-15 14:00',
                updateTime: '2024-02-18 09:30'
              }
            ]
          }
        ]
      },
      {
        id: 'folder-3',
        name: '数据库',
        type: 'folder',
        children: [
          {
            id: 'folder-3-1',
            name: 'MySQL 基础',
            type: 'folder',
            children: [
              {
                id: 'content-6',
                name: 'MySQL 增删改查',
                type: 'content',
                title: 'MySQL 增删改查操作',
                document: '<h2>MySQL 增删改查</h2><p>数据库的基本操作是每个开发者必须掌握的技能。</p><h3>插入数据 (INSERT)</h3><pre><code>INSERT INTO users (name, email) VALUES (\'张三\', \'zhangsan@example.com\')</code></pre><h3>查询数据 (SELECT)</h3><pre><code>SELECT * FROM users WHERE id = 1\nSELECT name, email FROM users ORDER BY create_time DESC</code></pre><h3>更新数据 (UPDATE)</h3><pre><code>UPDATE users SET email = \'new@example.com\' WHERE id = 1</code></pre><h3>删除数据 (DELETE)</h3><pre><code>DELETE FROM users WHERE id = 1</code></pre>',
                video: 'https://www.w3schools.com/html/mov_bbb.mp4',
                videoPoster: '',
                createTime: '2024-03-01 10:00',
                updateTime: '2024-03-05 11:20'
              }
            ]
          }
        ]
      },
      {
        id: 'folder-4',
        name: 'DevOps',
        type: 'folder',
        children: [
          {
            id: 'content-7',
            name: 'Docker 入门教程',
            type: 'content',
            title: 'Docker 入门完全指南',
            document: '<h2>Docker 入门完全指南</h2><p>Docker 是一个开源的容器化平台，让应用的打包、分发和运行变得简单。</p><h3>核心概念</h3><ul><li><strong>镜像 (Image)</strong>: 应用程序的模板</li><li><strong>容器 (Container)</strong>: 镜像的运行实例</li><li><strong>仓库 (Repository)</strong>: 存储和分发镜像的地方</li></ul><h3>常用命令</h3><pre><code># 拉取镜像\ndocker pull nginx\n\n# 运行容器\ndocker run -d -p 80:80 nginx\n\n# 查看运行中的容器\ndocker ps\n\n# 停止容器\ndocker stop container_id</code></pre><h3>Dockerfile 示例</h3><pre><code>FROM node:18-alpine\nWORKDIR /app\nCOPY package*.json ./\nRUN npm install\nCOPY . .\nEXPOSE 3000\nCMD ["npm", "start"]</code></pre>',
            video: 'https://www.w3schools.com/html/mov_bbb.mp4',
            videoPoster: '',
            createTime: '2024-03-10 09:00',
            updateTime: '2024-03-15 14:30'
          }
        ]
      }
    ]
  }
}

function findFolderRecursive(data, targetId) {
  if (!data) return null
  if (data.id === targetId) return data
  if (data.children) {
    for (let i = 0; i < data.children.length; i++) {
      const child = data.children[i]
      const result = findFolderRecursive(child, targetId)
      if (result) return result
    }
  }
  return null
}

function findContentRecursive(data, targetId) {
  if (!data) return null
  if (data.id === targetId && data.type === 'content') return data
  if (data.children) {
    for (let i = 0; i < data.children.length; i++) {
      const child = data.children[i]
      const result = findContentRecursive(child, targetId)
      if (result) return result
    }
  }
  return null
}

function searchRecursive(data, keyword, path, results) {
  if (!data) return
  const currentPath = path ? [...path, data.name] : [data.name]
  
  if (data.name && data.name.toLowerCase().includes(keyword.toLowerCase())) {
    if (data.type === 'content') {
      results.push({
        id: data.id,
        name: data.name,
        type: 'content',
        title: data.title,
        path: currentPath,
        video: data.video
      })
    } else if (data.type === 'folder') {
      results.push({
        id: data.id,
        name: data.name,
        type: 'folder',
        path: currentPath
      })
    }
  }
  
  if (data.children) {
    for (let i = 0; i < data.children.length; i++) {
      searchRecursive(data.children[i], keyword, currentPath, results)
    }
  }
}

function getPathRecursive(data, targetId, currentPath) {
  if (!data) return null
  const newPath = currentPath ? [...currentPath, { id: data.id, name: data.name }] : [{ id: data.id, name: data.name }]
  
  if (data.id === targetId) return newPath
  
  if (data.children) {
    for (let i = 0; i < data.children.length; i++) {
      const result = getPathRecursive(data.children[i], targetId, newPath)
      if (result) return result
    }
  }
  return null
}

export function getFolderContent(folderId) {
  if (folderId === 'root' || !folderId) {
    return mockData.root
  }
  return findFolderRecursive(mockData.root, folderId)
}

export function getContentDetail(contentId) {
  return findContentRecursive(mockData.root, contentId)
}

export function searchContent(keyword) {
  const results = []
  searchRecursive(mockData.root, keyword, null, results)
  return results
}

export function getBreadcrumbs(folderId) {
  const breadcrumbs = [{ id: 'root', name: '知识库' }]
  if (folderId === 'root' || !folderId) return breadcrumbs
  
  const path = getPathRecursive(mockData.root, folderId, null)
  if (path) {
    return [...breadcrumbs, ...path]
  }
  return breadcrumbs
}

export { mockData }
