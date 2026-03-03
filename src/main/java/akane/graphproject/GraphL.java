package akane.graphproject;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.Graph;
import com.brunomnsilva.smartgraph.graph.Vertex;

import java.util.*;

/**
 * Класс для работы с графами (ориентированными/неориентированными, взвешенными/невзвешенными).
 * Поддерживает основные алгоритмы теории графов.
 *
 * @author Осипов Михаил Николаевич
 * @version 2.1
 */
public class GraphL {
    private final int vertex; // Количество вершин
    private final int[][] matrix; // Матрица смежности
    private int edges; // Количество ребер

    // ------------------- Геттеры/Сеттеры -------------------

    /**
     * Конструктор копирования из SmartGraph-графа
     *
     * @param smartGraph исходный граф из библиотеки SmartGraph
     */
    public GraphL(Graph<String, String> smartGraph) {
        // 1. Собираем все метки вершин и сортируем по номеру
        List<String> labels = new ArrayList<>();
        for (Vertex<String> v : smartGraph.vertices()) {
            labels.add(v.element());
        }
        labels.sort(Comparator.comparingInt(s -> Integer.parseInt(s.substring(1))));

        this.vertex = labels.size();
        this.matrix = new int[vertex][vertex];
        this.edges = 0;

        // 2. Строим отображение метка→индекс
        Map<String, Integer> idx = new HashMap<>();
        for (int i = 0; i < labels.size(); i++) {
            idx.put(labels.get(i), i);
        }

        // 3. Проходим по всем рёбрам, копируем вес в матрицу
        for (Edge<String, String> e : smartGraph.edges()) {
            Vertex<String>[] ends = e.vertices();
            String fromLbl = ends[0].element();
            String toLbl = ends[1].element();

            int i = idx.get(fromLbl);
            int j = idx.get(toLbl);

            // парсим вес из вашей метки вида "Eij (w)"
            int weight = parseWeight(e.element());
            matrix[i][j] = weight;
            if (isUnoriented()) {
                matrix[j][i] = weight;
            }
            edges++;
        }

        // 4. Если граф неориентированный — каждое ребро учтено дважды
        if (isUnoriented()) {
            edges /= 2;
        }
    }

    /**
     * Создает граф из существующей матрицы смежности.
     *
     * @param vertex количество вершин
     * @param matrix готовая матрица смежности
     */
    public GraphL(int vertex, int[][] matrix) {
        this.vertex = vertex;
        this.matrix = matrix;
    }

    /**
     * Создает граф из списка смежности.
     *
     * @param vertex        количество вершин
     * @param adjacencyList список смежности
     * @param isWeighted    true - случайные веса (1-9), false - все рёбра веса 1
     */
    public GraphL(int vertex, List<List<Integer>> adjacencyList, boolean isWeighted) {
        Random rn = new Random();
        this.vertex = vertex;
        this.matrix = new int[vertex][vertex];
        this.edges = 0;
        // Преобразование списка смежности в матрицу смежности
        for (int i = 0; i < adjacencyList.size(); i++) {
            List<Integer> neighbors = adjacencyList.get(i);

            for (int j : neighbors) {
                // Генерируем новый вес для КАЖДОГО ребра
                int weight = isWeighted ? rn.nextInt(9) + 1 : 1;

                matrix[i][j] = weight;
                if (isUnoriented()) {
                    matrix[j][i] = weight; // Для неориентированного графа
                }
                edges++;
            }
        }
        if (isUnoriented()) edges /= 2;
    }

    public GraphL(int vertex, int[][] incidenceMatrix, boolean isWeighted) {
        Random rn = new Random();
        this.vertex = vertex;
        this.matrix = new int[vertex][vertex];
        this.edges = 0;

        for (int j = 0; j < incidenceMatrix[0].length; j++) {
            int u = -1, v = -1;
            for (int i = 0; i < vertex; i++) {
                if (incidenceMatrix[i][j] == 1) {
                    if (u == -1) u = i;
                    else v = i;
                } else if (incidenceMatrix[i][j] == -1) {
                    v = i;
                }
            }
            int weight = isWeighted ? rn.nextInt(9) + 1 : 1;
            if (v != -1) {
                matrix[u][v] = weight;
                if (isUnoriented()) matrix[v][u] = weight;
            } else if (u != -1) {
                matrix[u][u] = weight; // Петля
            }
            edges++;
        }
    }

    // ------------------- Конструкторы -------------------


    public GraphL(int vertex) {
        Scanner in = new Scanner(System.in);
        this.vertex = vertex;
        this.matrix = new int[vertex][vertex];

        System.out.println("Введите матрицу смежности " + vertex + "x" + vertex + ":");

        for (int i = 0; i < vertex; i++) {
            System.out.printf("%d-ая строка: ", i + 1);
            for (int j = 0; j < vertex; j++) {
                this.matrix[i][j] = in.nextInt();
            }
        }
    }

    public GraphL(int vertex, int edges) {
        this.vertex = vertex;
        this.edges = edges;
        this.matrix = new int[vertex][vertex];
        switch ((int) (Math.random() * (2)) + 1) {
            case 1:
                System.out.println("Построен неориентированный граф");
                buildUndirectedGraph(edges, false);
                break;
            case 2:
                System.out.println("Построен ориентированный граф");
                buildDirectedGraph(edges, false);
                break;
        }
    }

    /**
     * Извлекает вес из метки ребра "Eij (w)". Если скобок нет — возвращает 1.
     */
    private static int parseWeight(String edgeLabel) {
        int p = edgeLabel.lastIndexOf('(');
        int q = edgeLabel.lastIndexOf(')');
        if (p != -1 && q > p) {
            try {
                return Integer.parseInt(edgeLabel.substring(p + 1, q));
            } catch (NumberFormatException ignored) {
            }
        }
        return 1;
    }

    /**
     * Возвращает количество рёбер графа.
     *
     * @return число рёбер
     */
    public int getEdges() {
        return edges;
    }

    /**
     * Устанавливает количество рёбер.
     *
     * @param edges новое количество рёбер
     */
    public void setEdges(int edges) {
        this.edges = edges;
    }

    /**
     * Возвращает матрицу смежности.
     *
     * @return двумерный массив матрицы смежности
     */
    public int[][] getMatrix() {
        return matrix;
    }

    /**
     * Выводит матрицу смежности в консоль.
     */
    public void printMatrix() {
        for (int[] row : matrix) {
            for (int val : row)
                System.out.printf("%4s", val);
            System.out.println();
        }
    }

    private void buildUndirectedGraph(int edges, boolean isWeighted) {
        Random rn = new Random();
        int added1 = 0;
        while (added1 < edges) {
            int i = rn.nextInt(vertex);
            int j = rn.nextInt(vertex);
            if (i == j || matrix[i][j] == 0) {
                int weight = isWeighted ? rn.nextInt(9) + 1 : 1;
                matrix[i][j] = weight;
                matrix[j][i] = weight;
                added1++;
            }
        }
    }

    private void buildDirectedGraph(int edges, boolean isWeighted) {
        Random rn = new Random();
        int added2 = 0;
        while (added2 < edges) {
            int i = rn.nextInt(vertex);
            int j = rn.nextInt(vertex);
            if (i == j || matrix[i][j] == 0) {
                matrix[i][j] = isWeighted ? rn.nextInt(9) + 1 : 1;
                added2++;
            }
        }
    }


    //ПОСТРОЕНИЕ ДЕРЕВА ДЛЯ (10 и 11 ЗАДАЧ)
    public void generateTree() {
        Random rand = new Random();

        // Обнуляем матрицу
        for (int[] row : matrix) Arrays.fill(row, 0);

        // Построение дерева: соединяем каждую новую вершину с одной из предыдущих
        for (int i = 1; i < vertex; i++) {
            int j = rand.nextInt(i); // выбираем случайную вершину от 0 до i-1
            int weight = rand.nextInt(10) + 1; // вес от 1 до 10 (можно заменить на 1, если не нужны веса)
            matrix[i][j] = weight;
            matrix[j][i] = weight;
        }
        System.out.println("Случайное дерево построено.");
    }


    //ПРОВЕРКА НА ЭЙЛЕРОВ ГРАФ
    public String checkEulerian() {
        if (isUnoriented()) return checkEulerianUnoriented();
        else return checkEulerianOriented();
    }

    private String checkEulerianUnoriented() {
        if (countConnectedComponents() != 1) {
            return "Граф не связный -> не эйлеров";
        }
        int oddDegree = 0;
        for (int i = 0; i < vertex; i++) {
            int degree = 0;
            for (int j = 0; j < vertex; j++) {
                if (matrix[i][j] != 0) degree++;
            }
            if (degree % 2 != 0) oddDegree++;
        }
        if (oddDegree == 0) return "Эйлеров граф";
        else if (oddDegree == 2) return "Полуэйлеров граф";
        else return "Не эйлеров граф";
    }

    private String checkEulerianOriented() {
        if (countConnectedComponents() != 1) return "Граф не сильно связный -> не эйлеров";
        for (int i = 0; i < vertex; i++) {
            int out = 0, in = 0;
            for (int j = 0; j < vertex; j++) {
                out += matrix[i][j];
                in += matrix[j][i];
            }
            if (in != out) return "Не эйлеров граф"; //входная != выходной для вершины
        }
        return "Эйлеров граф";
    }


    // ВЫЧИСЛЕНИЕ СТЕПЕНИ ВЕРШИНЫ
    public List<String> degreeOfVertex() {
        if (isUnoriented()) return degreeOfVertexForUnoriented();
        else return degreeOfVertexForOriented();
    }

    private List<String> degreeOfVertexForOriented() {
        List<String> ans = new ArrayList<>();
        int in = 0;
        int out = 0;
        for (int i = 0; i < vertex; i++) {
            for (int j = 0; j < vertex; j++) {
                if (matrix[i][j] != 0) out++;
                if (matrix[j][i] != 0) in++;
            }
            ans.add(String.format("%d-я вершина: исходящая степень - %d, входящая степень - %d, общая степень - %d", i + 1, out, in, out + in));
            out = 0;
            in = 0;
        }
        return ans;
    }

    private List<String> degreeOfVertexForUnoriented() {
        List<String> ans = new ArrayList<>();
        int cnt = 0;
        for (int i = 0; i < vertex; i++) {
            for (int j = 0; j < vertex; j++) {
                if (matrix[i][j] != 0) cnt++;
            }
            ans.add(String.format("%d-я вершина имеет степень - %d", i + 1, cnt));
            cnt = 0;
        }
        return ans;
    }


    //ОБХОД В ГЛУБИНУ
    public List<Integer> dfs(int start) {
        boolean[] visited = new boolean[vertex];
        List<Integer> ans = new ArrayList<>();
        System.out.print("DFS обход: ");
        dfsRecursive(start - 1, visited, ans);
        System.out.println();
        return ans;
    }

    private void dfsRecursive(int v, boolean[] visited, List<Integer> ans) {
        visited[v] = true;
        ans.add(v + 1); // +1, если нумерация вершин с 1
        // Сначала собираем всех соседей вершины v
        List<Integer> neighbors = new ArrayList<>();
        for (int i = 0; i < vertex; i++) {
            if (matrix[v][i] != 0) {
                neighbors.add(i);
            }
        }
        // Затем рекурсивно обходим каждого соседа
        for (int neighbor : neighbors) {
            if (!visited[neighbor]) {
                dfsRecursive(neighbor, visited, ans);
            }
        }
    }


    //ОБХОД В ШИРИНУ
    public List<Integer> bfs(int start) {
        boolean[] visited = new boolean[vertex];
        Queue<Integer> queue = new LinkedList<>();
        List<Integer> ans = new ArrayList<>();

        visited[start - 1] = true;      // помечаем начальную вершину
        queue.add(start - 1);           // и добавляем в очередь

        System.out.print("BFS обход: ");

        while (!queue.isEmpty()) {
            int v = queue.poll();   // достаём вершину из очереди
//            System.out.print((v + 1) + " "); // выводим
            ans.add(v + 1);

            for (int i = 0; i < vertex; i++) {
                // если есть ребро и вершина ещё не посещалась
                if (matrix[v][i] != 0 && !visited[i]) {
                    visited[i] = true;
                    queue.add(i);
                }
            }
        }
        return ans;
    }


    //ВЫЧИСЛЕНИЕ КОМПОНЕНТ СВЯЗНОСТИ
    public int countConnectedComponentsForUnoriented() {
        boolean[] visited = new boolean[vertex];
        int count = 0;

        for (int i = 0; i < vertex; i++) {
            if (!visited[i]) {
                dfsRecursive(i, visited);
                count++;
            }
        }
        return count;
    }

    public int countConnectedComponentsForOriented() {
        boolean[] visited = new boolean[vertex];
        int count = 0;

        for (int i = 0; i < vertex; i++) {
            if (!visited[i]) {
                dfsRecursive(i, visited); // "односторонний" DFS
                count++;
            }
        }
        return count;
    }

    private void dfsRecursive(int v, boolean[] visited) {
        visited[v] = true;
        for (int i = 0; i < vertex; i++) {
            if (matrix[v][i] == 1 && !visited[i]) dfsRecursive(i, visited);
        }
    }

    public boolean isUnoriented() {
        for (int i = 0; i < vertex; i++) {
            for (int j = 0; j < vertex; j++) { // Проверяем только верхний треугольник
                if (matrix[i][j] != matrix[j][i]) return false;
            }
        }
        return true;
    }

    public int countConnectedComponents() {
        if (isUnoriented()) return countConnectedComponentsForUnoriented();
        else return countConnectedComponentsForOriented();
    }


    //ПРОВЕРКА НА ДВУДОЛЬНОСТЬ ГРАФОВ
    public String isBipartite() {
        int[] color = new int[vertex]; // 0 = не покрашен, 1 и -1 = цвета
        Arrays.fill(color, 0);

        for (int i = 0; i < vertex; i++) {
            if (matrix[i][i] != 0) return "Граф не двудольный (есть петли)";
        }

        for (int start = 0; start < vertex; start++) {
            if (color[start] != 0) continue;

            Queue<Integer> queue = new LinkedList<>();
            queue.add(start);
            color[start] = 1;

            while (!queue.isEmpty()) {
                int v = queue.poll();
                for (int u = 0; u < vertex; u++) {
                    if (matrix[v][u] != 0) {
                        if (color[u] == 0) {
                            color[u] = -color[v]; // красим в противоположный
                            queue.add(u);
                        } else if (color[u] == color[v])
                            return "Граф не двудольный"; // Одинаковый цвет у смежных - не двудольный
                    }
                }
            }
        }
        return "Граф двудольный";
    }


    //РАСКРАСКА ГРАФА
    public void colorGraph() {
        String[] result = new String[vertex]; // цвет для каждой вершины
        Arrays.fill(result, "не_раскрашен"); // заполняем массив не раскрашенными вершинами
        String[] colorsArray = {"Синий", "Белый", "Красный", "Голубой", "Черный", "Серый", "Розовый", "Желтый", "Оранжевый", "Зеленый", "Бирюзовый", "Бордовый", "Фиолетовый", "Коричневый", "Салатовый", "Хаки", "Бежевый", "Золотой", "Лиловый"};
        ArrayList<String> colors = new ArrayList<>(Arrays.asList(colorsArray));
        result[0] = colors.getFirst(); // первую вершину красим в цвет 0
        colors.removeFirst();
        // Временный массив для отметки доступных цветов
        boolean[] available = new boolean[colors.size()];
        // Назначаем цвета остальным вершинам
        for (int u = 1; u < vertex; u++) {
            Arrays.fill(available, true); // Все цвета доступны
            // Блокируем цвета соседей
            for (int v = 0; v < vertex; v++) {
                if (matrix[u][v] != 0 && !result[v].equals("не_раскрашен")) {
                    // Найдём индекс цвета соседа
                    for (int k = 0; k < colors.size(); k++) {
                        if (colors.get(k).equals(result[v])) {
                            available[k] = false;
                            break;
                        }
                    }
                }
            }
            // Ищем первый доступный цвет
            int cr;
            for (cr = 0; cr < colors.size(); cr++) {
                if (available[cr]) break;
            }

            result[u] = colors.get(cr); // Красим вершину
            colors.remove(cr);

        }
        // Печатаем результат
        System.out.println("Результат раскраски (вершина: цвет):");
        for (int i = 0; i < vertex; i++) {
            System.out.println((i + 1) + ": " + result[i]);
        }
    }


    //МАТРИЦА КРАТЧАЙШИХ ПУТЕЙ
    public void floydWarshall() {
        int INF = 1000000000;
        int[][] dist = new int[vertex][vertex];
        for (int i = 0; i < vertex; i++) {
            for (int j = 0; j < vertex; j++) {
                if (i == j) dist[i][j] = 0;
                else if (matrix[i][j] != 0) dist[i][j] = matrix[i][j]; // вес ребра
                else dist[i][j] = INF;
            }
        }
        for (int k = 0; k < vertex; k++) {
            for (int i = 0; i < vertex; i++) {
                for (int j = 0; j < vertex; j++) {
                    if (dist[i][k] < INF && dist[k][j] < INF)
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
                }
            }
        }
        System.out.println("Матрица кратчайших расстояний:");
        for (int i = 0; i < vertex; i++) {
            for (int j = 0; j < vertex; j++) {
                if (dist[i][j] == INF) System.out.printf("%4s", "I");
                else System.out.printf("%4s", dist[i][j]);
            }
            System.out.println();
        }
    }


    //АЛГОРИТМ ДИЙСКСТРЫ
    public void dijkstra(int startVertex) {
        int[] dist = new int[vertex];          // кратчайшие расстояния до вершин
        boolean[] visited = new boolean[vertex]; // посещённые вершины
        Arrays.fill(dist, Integer.MAX_VALUE);  // сначала все расстояния - бесконечность
        dist[startVertex] = 0;                 // расстояние до стартовой вершины = 0
        for (int count = 0; count < vertex - 1; count++) {
            int u = minDistance(dist, visited);
            visited[u] = true;

            for (int v = 0; v < vertex; v++) {
                if (!visited[v] && matrix[u][v] != 0 &&
                        dist[u] != Integer.MAX_VALUE &&
                        dist[u] + matrix[u][v] < dist[v]) {
                    dist[v] = dist[u] + matrix[u][v];
                }
            }
        }
        System.out.println("Кратчайшие расстояния от вершины " + (startVertex + 1) + ":");
        for (int i = 0; i < vertex; i++) {
            if (dist[i] == Integer.MAX_VALUE) System.out.println((i + 1) + ": недостижимо");
            else System.out.println((i + 1) + ": " + dist[i]);
        }
    }

    private int minDistance(int[] dist, boolean[] visited) {
        int min = Integer.MAX_VALUE, minIndex = -1;
        for (int v = 0; v < vertex; v++) {
            if (!visited[v] && dist[v] <= min) {
                min = dist[v];
                minIndex = v;
            }
        }
        return minIndex;
    }


    //КОДИРОВАНИЕ ПРЮФЕРА
    public List<Integer> encodePrufer() {
        int n = vertex;
        int[] degree = new int[n];
        int[][] tempMatrix = new int[n][n];

        // Копируем матрицу, чтобы не портить оригинал
        for (int i = 0; i < n; i++) System.arraycopy(matrix[i], 0, tempMatrix[i], 0, n);

        // Считаем степени вершин
        for (int i = 0; i < n; i++) {
            int deg = 0;
            for (int j = 0; j < n; j++) if (tempMatrix[i][j] != 0) deg++;
            degree[i] = deg;
        }

        List<Integer> pruferCode = new ArrayList<>();

        for (int count = 0; count < n - 2; count++) {
            int leaf = -1;

            // Найдём наименьшую вершину-лист (степень == 1)
            for (int i = 0; i < n; i++) {
                if (degree[i] == 1) {
                    leaf = i;
                    break;
                }
            }

            // Если не найдено — ошибка
            if (leaf == -1) throw new IllegalStateException("Граф не является деревом — не найдена вершина-лист");

            // Найдём соседа и добавим его в код
            for (int j = 0; j < n; j++) {
                if (tempMatrix[leaf][j] != 0) {
                    pruferCode.add(j + 1); // +1 чтобы индекс был от 1
                    tempMatrix[leaf][j] = 0;
                    tempMatrix[j][leaf] = 0;
                    degree[leaf]--;
                    degree[j]--;
                    break;
                }
            }
        }

        return pruferCode;
    }


    //ДЕКОДИРОВАНИЕ ПРЮФЕРА
    public int[][] decodePrufer(List<Integer> pruferCode, boolean isWeighted) {
        Random rn = new Random();
        int n = pruferCode.size() + 2;
        int[][] matrix = new int[n][n];
        int[] degree = new int[n];

        // Изначально все степени равны 1
        Arrays.fill(degree, 1);
        for (int node : pruferCode) degree[node - 1]++;

        for (int node : pruferCode) {
            // Найдём минимальную вершину-лист
            int leaf = -1;
            for (int i = 0; i < n; i++) {
                if (degree[i] == 1) {
                    leaf = i;
                    break;
                }
            }

            // Соединяем вершины node и leaf
            int u = node - 1;
            int v = leaf;

            matrix[u][v] = isWeighted ? rn.nextInt(10) + 1 : 1;
            ;
            matrix[v][u] = matrix[u][v];

            degree[u]--;
            degree[v]--;
        }

        // Последние две оставшиеся вершины
        int u = -1, v = -1;
        for (int i = 0; i < n; i++) {
            if (degree[i] == 1) {
                if (u == -1) u = i;
                else v = i;
            }
        }

        matrix[u][v] = 1;
        matrix[v][u] = 1;

        return matrix;
    }


    // АЛГОРИТМ ПРИМА
//    public void primMST() {
//        if (!isUnoriented()) System.out.println("Прим работает только для неориентированных графов!");
//        int[] parent = new int[vertex];
//        int[] key = new int[vertex];
//        boolean[] mstSet = new boolean[vertex];
//
//        Arrays.fill(key, Integer.MAX_VALUE);
//        key[0] = 0;
//        parent[0] = -1;
//
//        for (int count = 0; count < vertex - 1; count++) {
//            int u = minKey(key, mstSet);
//            mstSet[u] = true;
//            for (int v = 0; v < vertex; v++) {
//                if (matrix[u][v] != 0 && !mstSet[v] && matrix[u][v] < key[v]) {
//                    parent[v] = u;
//                    key[v] = matrix[u][v];
//                }
//            }
//        }
//
//        System.out.println("Минимальное остовное дерево:");
//        int totalWeight = 0;
//        for (int i = 1; i < vertex; i++) {
//            System.out.printf("%d - %d : %d\n", parent[i] + 1, i + 1, matrix[i][parent[i]]);
//            totalWeight += matrix[i][parent[i]];
//        }
//        System.out.println("Суммарный вес: " + totalWeight);
//    }

    private String getVertexName(int index) {
        return "V" + (index + 1);
    }

    public List<String[]> primMST() {
        boolean[] selected = new boolean[vertex];
        int[] minEdge = new int[vertex];
        int[] parent = new int[vertex];
        List<String[]> result = new ArrayList<>();

        Arrays.fill(minEdge, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        minEdge[0] = 0;

        for (int i = 0; i < vertex - 1; i++) {
            int u = -1;
            for (int j = 0; j < vertex; j++) {
                if (!selected[j] && (u == -1 || minEdge[j] < minEdge[u])) {
                    u = j;
                }
            }
            selected[u] = true;

            for (int v = 0; v < vertex; v++) {
                if (matrix[u][v] != 0 && !selected[v] && matrix[u][v] < minEdge[v]) {
                    minEdge[v] = matrix[u][v];
                    parent[v] = u;
                }
            }
        }

        // Формируем MST как список рёбер, не меняя matrix
        for (int v = 1; v < vertex; v++) {
            int u = parent[v];
            int weight = minEdge[v];
            String from = getVertexName(u);
            String to = getVertexName(v);
            String w = String.valueOf(weight);
            result.add(new String[]{from, to, w});
        }

        return result;
    }


    private int minKey(int[] key, boolean[] mstSet) {
        int min = Integer.MAX_VALUE, minIndex = -1;
        for (int v = 0; v < vertex; v++) {
            if (!mstSet[v] && key[v] < min) {
                min = key[v];
                minIndex = v;
            }
        }
        return minIndex;
    }


    // В GraphL:
    public List<String> dijkstraPaths(int startVertex) {
        // startVertex — 0‑based индекс
        int[] dist = new int[vertex];
        boolean[] used = new boolean[vertex];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[startVertex] = 0;

        for (int k = 0; k < vertex; k++) {
            // найти непомеченную вершину u с минимальным dist[u]
            int u = -1;
            for (int i = 0; i < vertex; i++) {
                if (!used[i] && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1 || dist[u] == Integer.MAX_VALUE) break;
            used[u] = true;

            // релаксировать все рёбра из u
            for (int v = 0; v < vertex; v++) {
                if (matrix[u][v] > 0 && dist[u] + matrix[u][v] < dist[v]) {
                    dist[v] = dist[u] + matrix[u][v];
                }
            }
        }

        List<String> result = new ArrayList<>();
        for (int i = 0; i < vertex; i++) {
            String line;
            if (dist[i] == Integer.MAX_VALUE) {
                line = String.format("%d: недостижимо", i + 1);
            } else {
                line = String.format("%d: %d", i + 1, dist[i]);
            }
            result.add(line);
        }
        return result;
    }

    // В GraphL:
    public List<Integer> dijkstraOrder(int startVertex) {
        int[] dist = new int[vertex];
        boolean[] used = new boolean[vertex];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[startVertex] = 0;

        List<Integer> order = new ArrayList<>();
        for (int k = 0; k < vertex; k++) {
            int u = -1;
            for (int i = 0; i < vertex; i++) {
                if (!used[i] && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1 || dist[u] == Integer.MAX_VALUE) break;
            used[u] = true;
            order.add(u + 1); // запоминаем 1‑based индекс

            for (int v = 0; v < vertex; v++) {
                if (matrix[u][v] > 0 && dist[u] + matrix[u][v] < dist[v]) {
                    dist[v] = dist[u] + matrix[u][v];
                }
            }
        }
        // Если нужно — добавим в конец все ещё недостижимые:
        for (int i = 0; i < vertex; i++) {
            if (!order.contains(i + 1)) order.add(i + 1);
        }
        return order;
    }

    public int[][] getFloydWarshallMatrix() {
        int INF = 1_000_000_000;
        int n = vertex;
        int[][] dist = new int[n][n];
        // копируем исходную матрицу
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) dist[i][j] = 0;
                else if (matrix[i][j] != 0) dist[i][j] = matrix[i][j];
                else dist[i][j] = INF;
            }
        }
        // алгоритм Флойда–Уоршелла
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }
        return dist;
    }
}