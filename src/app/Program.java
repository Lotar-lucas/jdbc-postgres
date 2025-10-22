package app;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import db.DB;
import entities.Order;
import entities.OrderStatus;
import entities.Product;

public class Program {

	public static void main(String[] args) throws SQLException {
		
		// Estabelece conexão com o banco de dados
		Connection conn = DB.getConnection();
	
		// Cria um Statement para executar consultas SQL
		Statement st = conn.createStatement();
			
		// Executa consulta JOIN entre as tabelas de pedidos, produtos e a tabela intermediária
		ResultSet rs = st.executeQuery("SELECT * FROM tb_order " +
      "INNER JOIN tb_order_product ON tb_order.id = tb_order_product.order_id " +
      "INNER JOIN tb_product ON tb_product.id = tb_order_product.product_id");

    // Mapas para evitar duplicação de objetos Order e Product
    Map<Long, Order> orderMap = new HashMap<>();
    Map<Long, Product> productMap = new HashMap<>();
    zc
		// Itera por cada linha do resultado da consulta
		while (rs.next()) {
      // Obtém o ID do pedido da linha atual
      Long orderId = rs.getLong("order_id");

      // Se o pedido ainda não foi criado, instancia e adiciona ao mapa
      if (orderMap.get(orderId) == null) {
        Order order = instantiateOrder(rs);
        orderMap.put(orderId, order);
      }

      // Obtém o ID do produto da linha atual
      Long productId = rs.getLong("product_id");

      // Se o produto ainda não foi criado, instancia e adiciona ao mapa
      if (productMap.get(productId) == null) {
        Product p = instantiateProduct(rs);
        productMap.put(productId, p);
      }

      // Adiciona o produto ao pedido correspondente
      orderMap.get(orderId).getProducts().add(productMap.get(productId));
		}

    // Imprime cada pedido com seus produtos
    for (Long order : orderMap.keySet()) {
      System.out.println(orderMap.get(order));

      // Imprime todos os produtos deste pedido
      for (Product product : orderMap.get(order).getProducts()) {
        System.out.println(product);
      }
      System.out.println();
    }
	}

  // Cria um objeto Order a partir dos dados do ResultSet
  private static Order instantiateOrder(ResultSet rs) throws SQLException {
    Order order = new Order();
    order.setId(rs.getLong("order_id"));
    order.setLatitude(rs.getDouble("latitude"));
    order.setLongitude(rs.getDouble("longitude"));
    order.setMoment(rs.getTimestamp("moment").toInstant());
    // Converte o código numérico do status para o enum OrderStatus
    order.setStatus(OrderStatus.values()[rs.getInt("status")]);

    return order;
  }

  // Cria um objeto Product a partir dos dados do ResultSet
  private static Product instantiateProduct(ResultSet rs) throws SQLException {
    Product p = new Product();
    p.setId(rs.getLong("product_id"));
    p.setDescription(rs.getString("description"));
    p.setName(rs.getString("name"));
    p.setImageUri(rs.getString("image_uri"));
    p.setPrice(rs.getDouble("price"));
    return p;
  }


}
